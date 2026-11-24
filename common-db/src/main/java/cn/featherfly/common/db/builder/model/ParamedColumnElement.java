
package cn.featherfly.common.db.builder.model;

import java.lang.reflect.Array;
import java.util.function.Predicate;

import cn.featherfly.common.db.FieldValueOperator;
import cn.featherfly.common.db.dialect.Dialect;
import cn.featherfly.common.lang.AssertIllegalArgument;
import cn.featherfly.common.repository.Params.ParamType;

/**
 * ParamedColumnElement .
 *
 * @author zhongj
 */
public abstract class ParamedColumnElement extends ColumnElement {

    /** The param. */
    protected Object param;

    /** The ignore strategy. */
    protected Predicate<Object> ignoreStrategy;

    /**
     * Instantiates a new paramed column element.
     *
     * @param dialect dialect
     * @param name name
     * @param param param
     * @param ignoreStrategy the ignore strategy
     */
    protected ParamedColumnElement(Dialect dialect, String name, Object param, Predicate<?> ignoreStrategy) {
        this(dialect, null, name, param, ignoreStrategy);
    }

    /**
     * Instantiates a new paramed column element.
     *
     * @param dialect dialect
     * @param tableAlias tableAlias
     * @param name name
     * @param param param
     * @param ignoreStrategy the ignore strategy
     */
    protected ParamedColumnElement(Dialect dialect, String tableAlias, String name, Object param,
        Predicate<?> ignoreStrategy) {
        super(dialect, tableAlias, name);
        this.param = param;
        setIgnoreStrategy(ignoreStrategy);
    }

    /**
     * 返回param.
     *
     * @return param
     */
    public Object getParam() {
        if (param instanceof ParamedColumnElement) {
            return ((ParamedColumnElement) param).getParam();
        } else if (param instanceof SqlElement) {
            return ParamType.NONE;
        }
        return param;
    }

    /**
     * 设置param.
     *
     * @param param param
     */
    public void setParam(Object param) {
        this.param = param;
    }

    /**
     * get ignoreStrategy value
     *
     * @return ignoreStrategy
     */
    public Predicate<?> getIgnoreStrategy() {
        return ignoreStrategy;
    }

    /**
     * set ignoreStrategy value
     *
     * @param ignoreStrategy ignoreStrategy
     */
    @SuppressWarnings("unchecked")
    public void setIgnoreStrategy(Predicate<?> ignoreStrategy) {
        AssertIllegalArgument.isNotNull(ignoreStrategy, "ignoreStrategy");
        this.ignoreStrategy = (Predicate<Object>) ignoreStrategy;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toSql() {
        if (ignore(param)) { // ignore
            return "";
        } else {
            return super.toSql();
        }
    }

    protected boolean ignore(Object value) {
        if (value instanceof SqlElement) {
            return true;
        }
        if (value == null) {
            return ignoreStrategy.test(value);
        }

        if (value instanceof FieldValueOperator) {
            return ignoreStrategy.test(((FieldValueOperator<?>) value).getValue());
        } else if (value.getClass().isArray()) {
            return ignoreArray(value);
        } else {
            return ignoreStrategy.test(value);
        }
    }

    private boolean ignoreArray(Object value) {
        int length = Array.getLength(value);

        if (length == 0) {
            return ignoreStrategy.test(null); // 使用null而不适用空数组可以规避类型错误
        }

        // 找出第一个非 null 的元素作为类型来源
        int firstNonNullIndex = -1;
        Object firstNonNull = null;
        for (int i = 0; i < length; i++) {
            Object element = Array.get(value, i);
            if (element != null) {
                firstNonNullIndex = i;
                firstNonNull = element;
                break;
            }
        }

        // 数组中所有元素都为 null，视为忽略
        if (firstNonNullIndex < 0) {
            return ignoreStrategy.test(null);
        }

        Class<?> type = getFieldValueType(firstNonNull);
        Object newArray = Array.newInstance(type, length);
        for (int i = 0; i < length; i++) {
            Array.set(newArray, i, unwrapFieldValueOperator(Array.get(value, i)));
        }
        return ignoreStrategy.test(newArray);
    }

    private Object unwrapFieldValueOperator(Object value) {
        return value instanceof FieldValueOperator ? ((FieldValueOperator<?>) value).getValue() : value;
    }

    private Class<?> getFieldValueType(Object value) {
        if (value == null) {
            return null;
        }
        return value instanceof FieldValueOperator ? ((FieldValueOperator<?>) value).getType() : value.getClass();
    }
}
