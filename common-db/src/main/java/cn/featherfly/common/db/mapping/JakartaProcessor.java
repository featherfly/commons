//
///*
// * All rights Reserved, Designed By zhongj
// * @Description:
// * @author: zhongj
// * @date: 2026-12-09 15:43:09
// * @Copyright: 2026 www.featherfly.cn Inc. All rights reserved.
// */
//package cn.featherfly.common.db.mapping;
//
//import java.math.BigDecimal;
//import java.sql.SQLType;
//import java.util.ArrayList;
//import java.util.Collection;
//import java.util.Collections;
//import java.util.List;
//
//import cn.featherfly.common.bean.BeanDescriptor;
//import cn.featherfly.common.bean.BeanProperty;
//import cn.featherfly.common.bean.matcher.BeanPropertyAnnotationMatcher;
//import cn.featherfly.common.constant.Chars;
//import cn.featherfly.common.db.Column;
//import cn.featherfly.common.db.Table;
//import cn.featherfly.common.db.dialect.Dialect;
//import cn.featherfly.common.db.dialect.PostgreSQLDialect;
//import cn.featherfly.common.db.jpa.ColumnDefault;
//import cn.featherfly.common.db.jpa.Comment;
//import cn.featherfly.common.db.metadata.TableType;
//import cn.featherfly.common.db.model.ReadonlyColumn;
//import cn.featherfly.common.db.model.ReadonlyTable;
//import cn.featherfly.common.lang.ClassUtils;
//import cn.featherfly.common.lang.Lang;
//import cn.featherfly.common.lang.Str;
//import cn.featherfly.common.operator.LogicOperator;
//import cn.featherfly.common.repository.Index;
//import cn.featherfly.common.repository.id.IdGenerator;
//import cn.featherfly.common.repository.id.IdGeneratorManager;
//import cn.featherfly.common.repository.mapping.PrimaryKey;
//import jakarta.persistence.Embedded;
//import jakarta.persistence.GeneratedValue;
//import jakarta.persistence.GenerationType;
//import jakarta.persistence.Id;
//import jakarta.persistence.ManyToMany;
//import jakarta.persistence.ManyToOne;
//import jakarta.persistence.OneToMany;
//import jakarta.persistence.OneToOne;
//import jakarta.persistence.UniqueConstraint;
//
///**
// * JavaxProcessor.
// * TODO 先注释，因为需要jdk11，后续加入外部依赖
// * @author zhongj
// */
//public class JakartaProcessor implements JpaProcessor {
//
//    private final Dialect dialect;
//
//    private final SqlTypeMappingManager sqlTypeMappingManager;
//
//    /** The id generator manager. */
//    protected final IdGeneratorManager idGeneratorManager;
//
//    /**
//     * Instantiates a new javax processor.
//     *
//     * @param dialect the dialect
//     * @param sqlTypeMappingManager the sql type mapping manager
//     * @param idGeneratorManager the id generator manager
//     */
//    public JakartaProcessor(Dialect dialect, SqlTypeMappingManager sqlTypeMappingManager,
//        IdGeneratorManager idGeneratorManager) {
//        super();
//        this.dialect = dialect;
//        this.sqlTypeMappingManager = sqlTypeMappingManager;
//        this.idGeneratorManager = idGeneratorManager;
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public Table getTable(BeanDescriptor<?> beanDescriptor) {
//        Comment comment = beanDescriptor.getAnnotation(Comment.class);
//        String remark = "";
//        if (comment != null) {
//            remark = comment.value();
//        }
//
//        String name = null;
//        String catalog = null;
//        String schema = null;
//        jakarta.persistence.Table table = beanDescriptor.getAnnotation(jakarta.persistence.Table.class);
//        if (table != null) {
//            name = table.name();
//            catalog = table.catalog();
//            schema = table.schema();
//        }
//
//        return new ReadonlyTable(TableType.TABLE.name(), name, remark, catalog, schema);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public Column getColumn(BeanProperty<?, ?> beanProperty) {
//        jakarta.persistence.Column column = beanProperty.getAnnotation(jakarta.persistence.Column.class);
//
//        ReadonlyColumn.Builder builder = ReadonlyColumn.builder();
//        int size = 0;
//        if (column != null) {
//            size =
//                ClassUtils.isParent(CharSequence.class, beanProperty.getType()) ? column.length() : column.precision();
//
//            builder.decimalDigits(column.scale());
//            builder.insertable(column.insertable());
//            builder.updatable(column.updatable());
//            builder.unique(column.unique());
//            builder.nullable(column.nullable());
//            builder.primaryKey(beanProperty.hasAnnotation(jakarta.persistence.Id.class));
//        } else {
//            // @Column length的默认值
//            if (beanProperty.getType() == String.class) {
//                size = 255;
//            } else if (beanProperty.getType() == Double.class || beanProperty.getType() == Double.TYPE
//                || beanProperty.getType() == Float.class || beanProperty.getType() == Float.TYPE
//                || beanProperty.getType() == BigDecimal.class) {
//                size = 12;
//                builder.decimalDigits(2);
//            }
//        }
//
//        if (size == 0) {
//            SQLType sqlType = sqlTypeMappingManager.getSqlType(beanProperty.getType());
//            size = dialect.getDefaultSize(sqlType);
//        }
//
//        ColumnDefault columnDefault = beanProperty.getAnnotation(ColumnDefault.class);
//        if (columnDefault != null) {
//            builder.defaultValue(columnDefault.value());
//        }
//        Comment comment = beanProperty.getAnnotation(Comment.class);
//        if (comment != null) {
//            builder.remark(comment.value());
//        }
//        if (beanProperty.getType().isEnum() && !sqlTypeMappingManager.isEnumWithOrdinal()) {
//            size = dialect.getDefaultSize(sqlTypeMappingManager.getEnumOrdinalType());
//        }
//        builder.size(size);
//
//        return builder.build();
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isTransient(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(jakarta.persistence.Transient.class)
//            || beanProperty.hasAnnotation(java.beans.Transient.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public void setIdGenerator(JdbcPropertyMapping propertyMapping, BeanProperty<?, ?> bp, String tableName,
//        String columnName) {
//        GeneratedValue generatedValue = bp.getAnnotation(GeneratedValue.class);
//
//        IdGenerator idGenerator = null;
//        if (generatedValue == null
//            || Lang.isEmpty(generatedValue.generator()) && generatedValue.strategy() == GenerationType.AUTO) {
//            // 没有指定IdGenerator，默认为AUTO
//            // 使用dialect提供的默认IdGenerator
//            idGenerator = dialect.getIdGenerator(tableName, columnName);
//            if (idGenerator == null) {
//                throw new JdbcMappingException(
//                    Str.format("database {} not supported GenerationType.AUTO", dialect.getDatabaseName()));
//            }
//        } else {
//            String generatorName = generatedValue.generator();
//            idGenerator = idGeneratorManager.get(generatorName);
//            if (idGenerator == null) {
//                throw new JdbcMappingException(Str.format("No IdGenerator named {} was found", generatorName));
//            }
//        }
//        PrimaryKey primaryKey = new PrimaryKey(idGenerator, idGenerator.isDatabaseGeneration());
//        propertyMapping.setPrimaryKey(primaryKey);
//
//        if (propertyMapping.isAutoincrement() && dialect instanceof PostgreSQLDialect) {
//            propertyMapping.setIgnoreAtInsert(true);
//        }
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public Collection<BeanProperty<?, ?>> findMappingProperties(BeanDescriptor<?> beanDescriptor) {
//        return beanDescriptor.findBeanPropertys(
//            new BeanPropertyAnnotationMatcher(LogicOperator.OR, Id.class, jakarta.persistence.Column.class,
//                Embedded.class));
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isColumnAnnotated(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(jakarta.persistence.Column.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isPrimaryKey(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(Id.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isEmbedded(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(Embedded.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isManyToOne(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(ManyToOne.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isOneToOne(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(OneToOne.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isOneToMany(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(OneToMany.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public boolean isManyToMany(BeanProperty<?, ?> beanProperty) {
//        return beanProperty.hasAnnotation(ManyToMany.class);
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public Collection<BeanProperty<?, ?>> findPrimaryKeyProperties(BeanDescriptor<?> beanDescriptor) {
//        return beanDescriptor.findBeanPropertys(new BeanPropertyAnnotationMatcher(Id.class));
//    }
//
//    /**
//     * {@inheritDoc}
//     */
//    @Override
//    public List<Index> createIndexs(BeanDescriptor<?> beanDescriptor) {
//        jakarta.persistence.Table table = beanDescriptor.getAnnotation(jakarta.persistence.Table.class);
//        if (table == null) {
//            return Collections.emptyList();
//        }
//        List<Index> indexs = new ArrayList<>();
//        if (table != null) {
//            for (jakarta.persistence.Index index : table.indexes()) {
//                indexs.add(new Index(index.name(), index.columnList().split(Chars.COMMA), index.unique()));
//            }
//            for (UniqueConstraint unique : table.uniqueConstraints()) {
//                indexs.add(new Index(unique.name(), unique.columnNames(), true));
//            }
//        }
//        return indexs;
//    }
//
//}
