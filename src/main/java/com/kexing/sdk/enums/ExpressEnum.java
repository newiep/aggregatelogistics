package com.kexing.sdk.enums;

/**
 * 电子面单打印类型.
 *
 * @author Ze.Wang
 * @since 0.0.1
 */
public enum ExpressEnum implements ValueEnum<Integer> {

    /**
     * 需要签回单
     */
    NEED_SIGN_BACK(1),

    /**
     * 不需要签回单
     */
    DONT_SIGN_BACK(0),

    /**
     * 签回单类型，纸质
     */
    SIGN_TYPE_FILE(1),

    /**
     * 签回单类型，电子
     */
    SIGN_TYPE_PHOTO(2),
    ;

    private final Integer value;

    ExpressEnum(Integer value) {
        this.value = value;
    }

    /**
     * Get enum value.
     *
     * @return enum value
     */
    @Override
    public Integer getValue() {
        return value;
    }
}
