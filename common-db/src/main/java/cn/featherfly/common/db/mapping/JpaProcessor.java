
/*
 * All rights Reserved, Designed By zhongj
 * @Description:
 * @author: zhongj
 * @date: 2026-12-09 15:43:09
 * @Copyright: 2026 www.featherfly.cn Inc. All rights reserved.
 */
package cn.featherfly.common.db.mapping;

import java.util.Collection;
import java.util.List;

import cn.featherfly.common.bean.BeanDescriptor;
import cn.featherfly.common.bean.BeanProperty;
import cn.featherfly.common.db.Column;
import cn.featherfly.common.db.Table;
import cn.featherfly.common.repository.Index;

/**
 * JpaProcessor.
 * 
 * @author zhongj
 */
public interface JpaProcessor {

    /**
     * Gets the table.
     *
     * @param beanDescriptor the bean descriptor
     * @return the table
     */
    Table getTable(BeanDescriptor<?> beanDescriptor);

    /**
     * Gets the column.
     *
     * @param beanProperty the bean property
     * @return the column
     */
    Column getColumn(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is column annotated.
     *
     * @param beanProperty the bean property
     * @return true, if is column annotated
     */
    boolean isColumnAnnotated(BeanProperty<?, ?> beanProperty);

    /**
     * Sets the id generator.
     *
     * @param propertyMapping the property mapping
     * @param bp the bp
     * @param tableName the table name
     * @param columnName the column name
     */
    void setIdGenerator(JdbcPropertyMapping propertyMapping, BeanProperty<?, ?> bp, String tableName,
        String columnName);

    /**
     * Checks if is primary key.
     *
     * @param beanProperty the bean property
     * @return true, if is primary key
     */
    boolean isPrimaryKey(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is embedded.
     *
     * @param beanProperty the bean property
     * @return true, if is embedded
     */
    boolean isEmbedded(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is many to one.
     *
     * @param beanProperty the bean property
     * @return true, if is many to one
     */
    boolean isManyToOne(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is one to one.
     *
     * @param beanProperty the bean property
     * @return true, if is one to one
     */
    boolean isOneToOne(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is one to many.
     *
     * @param beanProperty the bean property
     * @return true, if is one to many
     */
    boolean isOneToMany(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is many to many.
     *
     * @param beanProperty the bean property
     * @return true, if is many to many
     */
    boolean isManyToMany(BeanProperty<?, ?> beanProperty);

    /**
     * Checks if is transient.
     *
     * @param beanProperty the bean property
     * @return true, if is transient
     */
    boolean isTransient(BeanProperty<?, ?> beanProperty);

    /**
     * Find mapping properties.
     *
     * @param beanDescriptor the bean descriptor
     * @return mapping properties collection
     */
    Collection<BeanProperty<?, ?>> findMappingProperties(BeanDescriptor<?> beanDescriptor);

    /**
     * Find primary key properties.
     *
     * @param beanDescriptor the bean descriptor
     * @return primary key properties collection
     */
    Collection<BeanProperty<?, ?>> findPrimaryKeyProperties(BeanDescriptor<?> beanDescriptor);

    /**
     * Creates the indexs.
     *
     * @param beanDescriptor the bean descriptor
     * @return the list
     */
    List<Index> createIndexs(BeanDescriptor<?> beanDescriptor);
}
