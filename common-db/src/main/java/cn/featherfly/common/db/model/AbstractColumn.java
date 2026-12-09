
package cn.featherfly.common.db.model;

import java.sql.SQLType;

import cn.featherfly.common.db.Column;
import cn.featherfly.common.db.Table;

/**
 * AbstractColumn.
 *
 * @author zhongj
 */
public abstract class AbstractColumn implements Column {

    /** The name. */
    protected String name;

    /** The sql type. */
    protected SQLType sqlType;

    /** The type. */
    protected int type;

    /** The type name. */
    protected String typeName;

    /** The size. */
    protected int size;

    /** The remark. */
    protected String remark = "";

    /** The default value. */
    protected String defaultValue;

    /** The nullable. */
    protected boolean nullable = true;

    /** The column index. */
    protected int columnIndex;

    /** The primary key. */
    protected boolean primaryKey;

    /** 小数位数. */
    protected int decimalDigits;

    /** The autoincrement. */
    protected boolean autoincrement;

    protected boolean unique;

    protected boolean insertable = true;

    protected boolean updatable = true;

    /** The table. */
    protected Table table;

    /**
     * Instantiates a new abstract column.
     */
    protected AbstractColumn() {
        super();
    }

    /**
     * Instantiates a new abstract column.
     *
     * @param name the name
     */
    protected AbstractColumn(String name) {
        super();
        this.name = name;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (autoincrement ? 1231 : 1237);
        result = prime * result + columnIndex;
        result = prime * result + decimalDigits;
        result = prime * result + (defaultValue == null ? 0 : defaultValue.hashCode());
        result = prime * result + (insertable ? 1231 : 1237);
        result = prime * result + (name == null ? 0 : name.hashCode());
        result = prime * result + (nullable ? 1231 : 1237);
        result = prime * result + (primaryKey ? 1231 : 1237);
        result = prime * result + (remark == null ? 0 : remark.hashCode());
        result = prime * result + size;
        result = prime * result + (sqlType == null ? 0 : sqlType.hashCode());
        result = prime * result + (table == null ? 0 : table.hashCode());
        result = prime * result + type;
        result = prime * result + (typeName == null ? 0 : typeName.hashCode());
        result = prime * result + (unique ? 1231 : 1237);
        result = prime * result + (updatable ? 1231 : 1237);
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null) {
            return false;
        }
        if (getClass() != obj.getClass()) {
            return false;
        }
        AbstractColumn other = (AbstractColumn) obj;
        if (autoincrement != other.autoincrement) {
            return false;
        }
        if (columnIndex != other.columnIndex) {
            return false;
        }
        if (decimalDigits != other.decimalDigits) {
            return false;
        }
        if (defaultValue == null) {
            if (other.defaultValue != null) {
                return false;
            }
        } else if (!defaultValue.equals(other.defaultValue)) {
            return false;
        }
        if (insertable != other.insertable) {
            return false;
        }
        if (name == null) {
            if (other.name != null) {
                return false;
            }
        } else if (!name.equals(other.name)) {
            return false;
        }
        if (nullable != other.nullable) {
            return false;
        }
        if (primaryKey != other.primaryKey) {
            return false;
        }
        if (remark == null) {
            if (other.remark != null) {
                return false;
            }
        } else if (!remark.equals(other.remark)) {
            return false;
        }
        if (size != other.size) {
            return false;
        }
        if (sqlType == null) {
            if (other.sqlType != null) {
                return false;
            }
        } else if (!sqlType.equals(other.sqlType)) {
            return false;
        }
        if (table == null) {
            if (other.table != null) {
                return false;
            }
        } else if (!table.equals(other.table)) {
            return false;
        }
        if (type != other.type) {
            return false;
        }
        if (typeName == null) {
            if (other.typeName != null) {
                return false;
            }
        } else if (!typeName.equals(other.typeName)) {
            return false;
        }
        if (unique != other.unique) {
            return false;
        }
        if (updatable != other.updatable) {
            return false;
        }
        return true;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return "Column [name=" + name + ", sqlType=" + sqlType + ", type=" + type + ", typeName=" + typeName + ", size="
            + size + ", remark=" + remark + ", defaultValue=" + defaultValue + ", nullable=" + nullable
            + ", columnIndex=" + columnIndex + ", primaryKey=" + primaryKey + ", decimalDigits=" + decimalDigits
            + ", autoincrement=" + autoincrement + "]";
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getType() {
        return type;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getTypeName() {
        return typeName;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getSize() {
        return size;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getRemark() {
        return remark;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getDefaultValue() {
        return defaultValue;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isNullable() {
        return nullable;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getColumnIndex() {
        return columnIndex;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isPrimaryKey() {
        return primaryKey;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int getDecimalDigits() {
        return decimalDigits;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isAutoincrement() {
        return autoincrement;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public SQLType getSqlType() {
        return sqlType;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Table getTable() {
        return table;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isUnique() {
        return unique;
    }

    @Override
    public boolean isInsertable() {
        return insertable;
    }

    @Override
    public boolean isUpdatable() {
        return updatable;
    }
}
