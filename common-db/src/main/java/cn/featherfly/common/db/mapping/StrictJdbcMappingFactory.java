
package cn.featherfly.common.db.mapping;

import java.io.Serializable;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import cn.featherfly.common.bean.BeanDescriptor;
import cn.featherfly.common.bean.BeanProperty;
import cn.featherfly.common.bean.PropertyAccessor;
import cn.featherfly.common.bean.PropertyAccessorFactory;
import cn.featherfly.common.db.Table;
import cn.featherfly.common.db.dialect.Dialect;
import cn.featherfly.common.db.metadata.DatabaseMetadata;
import cn.featherfly.common.lang.Lang;
import cn.featherfly.common.lang.SystemPropertyUtils;
import cn.featherfly.common.repository.mapping.ClassNameConversion;
import cn.featherfly.common.repository.mapping.PropertyMapping.Mode;
import cn.featherfly.common.repository.mapping.PropertyNameConversion;

/**
 * StrictJdbcMappingFactory.
 *
 * @author zhongj
 */
public class StrictJdbcMappingFactory extends AbstractJdbcMappingFactory {

    /**
     * Instantiates a new strict jdbc mapping factory.
     *
     * @param metadata the metadata
     * @param dialect the dialect
     * @param sqlTypeMappingManager the sql type mapping manager
     * @param jpaProcessor the jpa processor
     * @param propertyAccessorFactory the property accessor factory
     */
    public StrictJdbcMappingFactory(DatabaseMetadata metadata, Dialect dialect,
        SqlTypeMappingManager sqlTypeMappingManager, JpaProcessor jpaProcessor,
        PropertyAccessorFactory propertyAccessorFactory) {
        this(metadata, dialect, sqlTypeMappingManager, jpaProcessor, null, null, propertyAccessorFactory);
    }

    /**
     * Instantiates a new strict jdbc mapping factory.
     *
     * @param metadata the metadata
     * @param dialect the dialect
     * @param sqlTypeMappingManager the sql type mapping manager
     * @param jpaProcessor the jpa processor
     * @param classNameConversions the class name conversions
     * @param propertyNameConversions the property name conversions
     * @param propertyAccessorFactory the property accessor factory
     */
    public StrictJdbcMappingFactory(DatabaseMetadata metadata, Dialect dialect,
        SqlTypeMappingManager sqlTypeMappingManager, JpaProcessor jpaProcessor,
        List<ClassNameConversion> classNameConversions, List<PropertyNameConversion> propertyNameConversions,
        PropertyAccessorFactory propertyAccessorFactory) {
        super(metadata, dialect, sqlTypeMappingManager, jpaProcessor, classNameConversions,
            propertyNameConversions, propertyAccessorFactory);
        setCheckMapping(true);
    }

    /**
     * {@inheritDoc}
     */
    @SuppressWarnings("unchecked")
    @Override
    protected <T> JdbcClassMapping<T> createClassMapping(Class<T> type) {
        Map<String, JdbcPropertyMapping> tableMapping = new LinkedHashMap<>();
        StringBuilder logInfo = new StringBuilder();
        // 从对象中读取有Column的列，找到显示映射，使用scan扫描
        BeanDescriptor<T> bd = BeanDescriptor.getBeanDescriptor(type);
        String tableName = getMappingTableName(type);
        tableName = dialect.convertTableOrColumnName(tableName);

        Table table = jpaProcessor.getTable(bd);
        // object to db 严格按照对象映射
        //        if (Lang.isEmpty(schema)) {
        //            schema = dialect.getDefaultSchema(metadata.getName());
        //        }
        if (logger.isDebugEnabled()) {
            logInfo.append(
                String.format("###%s类%s映射到表%s", SystemPropertyUtils.getLineSeparator(), type.getName(), tableName));
        }

        // YUFEI_TEST 需要测试看classLoader是否正常
        PropertyAccessor<
            T> propertyAccessor = propertyAccessorFactory.create(type, Thread.currentThread().getContextClassLoader());
        boolean findPk = false;
        int pkNo = 0;
        for (BeanProperty<?, ?> beanProperty : bd.getBeanProperties()) {
            if (mappingWithJpa(tableName, (BeanProperty<Object, Serializable>) beanProperty, tableMapping,
                (PropertyAccessor<Object>) propertyAccessor, logInfo)) {
                findPk = true;
                pkNo++;
            }
        }
        if (!findPk) {
            throw new JdbcMappingException("#id.map.not.exists", new Object[] { type.getName() });
        }
        if (checkMapping) {
            Table tm = getMappingTable(tableName);
            checkMapping(bd, tableMapping, tm);
        }
        if (logger.isDebugEnabled()) {
            logger.debug(logInfo.toString());
        }

        // 检查tableMapping
        checkTableMapping(tableMapping);

        // 形成映射对象
        JdbcClassMapping<T> classMapping =
            new JdbcClassMapping<>(type, tableName, table.getSchema(), table.getRemark());
        classMapping.addIndexs(jpaProcessor.createIndexs(bd));

        classMapping.addPropertyMappings(tableMapping.values().stream()
            .sorted((p1, p2) -> p1.getIndex() < p2.getIndex() ? -1 : 1).collect(Collectors.toList()));
        if (pkNo > 1) {
            classMapping.getPropertyMappings().forEach(pm -> {
                if (pm.isPrimaryKey()) {
                    pm.setAutoincrement(false);
                }
            });
        }
        logger.debug("class mapping {}", classMapping.toString());
        return classMapping;
    }

    private boolean mappingWithJpa(String tableName, BeanProperty<Object, Serializable> beanProperty,
        Map<String, JdbcPropertyMapping> tableMapping, PropertyAccessor<Object> propertyAccessor,
        StringBuilder logInfo) {
        if (isTransient(beanProperty, logInfo)) {
            return false;
        }
        boolean isPk = jpaProcessor.isPrimaryKey(beanProperty);
        JdbcPropertyMapping mapping = new JdbcPropertyMapping();

        if (jpaProcessor.isEmbedded(beanProperty)) {
            mappinEmbedded(mapping, beanProperty, propertyAccessor, logInfo);
            tableMapping.put(mapping.getRepositoryFieldName(), mapping);
        } else {
            String columnName = getMappingColumnName(beanProperty);
            if (Lang.isNotEmpty(columnName)) {
                columnName = dialect.convertTableOrColumnName(columnName);
                //                setJavaSqlTypeMapper(mapping, beanProperty);
                //                setPropertyMapping(mapping, beanProperty);
                mapping.setProperty(propertyAccessor.getProperty(beanProperty.getIndex()));
                mapping.setSetter(mapping.getProperty()::set);
                mapping.setGetter(mapping.getProperty()::get);
                if (isPk) {
                    setIdGenerator(mapping, beanProperty, tableName, columnName);
                }
                if (jpaProcessor.isManyToOne(beanProperty) || jpaProcessor.isOneToOne(beanProperty)) {
                    mappingForeignKey(mapping, beanProperty, columnName, propertyAccessor, logInfo);
                } else if (jpaProcessor.isOneToMany(beanProperty)) {
                    // IMPLSOON 一对多还未实现
                    throw new JdbcMappingException("unimplemented");
                } else if (jpaProcessor.isManyToMany(beanProperty)) {
                    // IMPLSOON 多对多还未实现
                    throw new JdbcMappingException("unimplemented");
                } else {
                    mapping.setRepositoryFieldName(columnName);
                    setColumnMapping(mapping, beanProperty);
                    mapping.setNullable(!isPk);
                }
                tableMapping.put(mapping.getRepositoryFieldName(), mapping);
                if (logger.isDebugEnabled()) {
                    logInfo.append(String.format("%s###\t%s -> %s", SystemPropertyUtils.getLineSeparator(),
                        mapping.getPropertyName(), mapping.getRepositoryFieldName()));
                }
            }
        }
        return isPk;
    }

    private void mappinEmbedded(JdbcPropertyMapping mapping, BeanProperty<?, ? extends Serializable> beanProperty,
        PropertyAccessor<Object> propertyAccessor, StringBuilder logInfo) {
        mapping.setMode(Mode.EMBEDDED);
        setPropertyMapping(mapping, beanProperty);
        mapping.setProperty(propertyAccessor.getProperty(beanProperty.getIndex()));
        mapping.setSetter(mapping.getProperty()::set);
        mapping.setGetter(mapping.getProperty()::get);
        BeanDescriptor<?> bd = BeanDescriptor.getBeanDescriptor(beanProperty.getType());
        for (BeanProperty<?, ?> obp : bd.getBeanProperties()) {
            if (isTransient(obp, logInfo)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            BeanProperty<?, Serializable> bp = (BeanProperty<?, Serializable>) obp;
            String columnName = getMappingColumnName(bp);
            columnName = dialect.convertTableOrColumnName(columnName);
            JdbcPropertyMapping columnMapping = new JdbcPropertyMapping();
            columnMapping.setRepositoryFieldName(columnName);
            //            setJavaSqlTypeMapper(columnMapping, bp);
            //            setPropertyMapping(columnMapping, bp);
            mapping.setProperty(
                propertyAccessor.getProperty(mapping.getPropertyIndex(), columnMapping.getPropertyIndex()));
            columnMapping.setSetter((obj, value) -> propertyAccessor.setPropertyValue(obj,
                new int[] { mapping.getPropertyIndex(), columnMapping.getPropertyIndex() }, value));
            columnMapping.setGetter(obj -> (Serializable) propertyAccessor.getPropertyValue(obj,
                mapping.getPropertyIndex(), columnMapping.getPropertyIndex()));
            if (logger.isDebugEnabled()) {
                logInfo.append(String.format("%s###\t%s -> %s", SystemPropertyUtils.getLineSeparator(),
                    mapping.getPropertyName() + "." + columnMapping.getPropertyName(),
                    columnMapping.getRepositoryFieldName()));
            }
            setColumnMapping(columnMapping, bp);
            mapping.add(columnMapping);
        }
    }

    //    private void mappingForeignKey(JdbcPropertyMapping mapping, BeanProperty<?, ?> beanProperty, String columnName,
    //        PropertyAccessor<Object> propertyAccessor, StringBuilder logInfo) {
    //        mapping.setMode(Mode.MANY_TO_ONE);
    //        BeanDescriptor<?> bd = BeanDescriptor.getBeanDescriptor(beanProperty.getType());
    //        Collection<BeanProperty<?, ?>> bps = bd.findBeanPropertys(new BeanPropertyAnnotationMatcher(Id.class));
    //        if (Lang.isEmpty(bps)) {
    //            throw new JdbcMappingException("#no.id.property", new Object[] { beanProperty.getType().getName() });
    //        }
    //        for (BeanProperty<?, ?> bp : bps) {
    //            JdbcPropertyMapping columnMapping = new JdbcPropertyMapping();
    //            columnMapping.setRepositoryFieldName(columnName);
    //            setJavaSqlTypeMapper(columnMapping, bp);
    //            setPropertyMapping(columnMapping, bp);
    //            columnMapping.setSetter((obj, value) -> propertyAccessor.setPropertyValue(obj,
    //                new int[] { mapping.getPropertyIndex(), columnMapping.getPropertyIndex() }, value));
    //            columnMapping.setGetter(obj -> propertyAccessor.getPropertyValue(obj,
    //                new int[] { mapping.getPropertyIndex(), columnMapping.getPropertyIndex() }));
    //            columnMapping.setPrimaryKey(mapping.getPrimaryKey());
    //            if (logger.isDebugEnabled()) {
    //                logInfo.append(String.format("%s###\t%s -> %s", SystemPropertyUtils.getLineSeparator(),
    //                    mapping.getPropertyName() + "." + columnMapping.getPropertyName(),
    //                    columnMapping.getRepositoryFieldName()));
    //            }
    //            setColumnMapping(columnMapping, bp);
    //            mapping.add(columnMapping);
    //        }
    //    }

    private <T> void checkMapping(BeanDescriptor<T> bd, Map<String, JdbcPropertyMapping> tableMapping, Table table) {
        Map<String, JdbcPropertyMapping> fieldPropertyMap = getFieldProperyMap(tableMapping);
        fieldPropertyMap.forEach((fieldName, property) -> {
            if (!table.hasColumn(fieldName)) {
                throw new JdbcMappingException("#field.not.exists",
                    new Object[] { bd.getType().getName(), property.getPropertyName(), fieldName });
            }
        });
    }

    private Map<String, JdbcPropertyMapping> getFieldProperyMap(Map<String, JdbcPropertyMapping> tableMapping) {
        Map<String, JdbcPropertyMapping> nameSet = new HashMap<>();
        tableMapping.forEach((k, v) -> {
            if (Lang.isNotEmpty(k)) {
                nameSet.put(k, v);
            } else {
                if (Lang.isNotEmpty(v.getPropertyMappings())) {
                    v.getPropertyMappings().forEach(pm -> {
                        nameSet.put(pm.getRepositoryFieldName(), pm);
                    });
                }
            }
        });
        return nameSet;
    }
}
