package io.github.opstrue.contract.enums;

/**
 * Immutable value holder for a common-enum constant: numeric code, stable name
 * and display text. Enum constants typically delegate their accessors to an instance.
 */
public class EnumDelegate implements CommonEnum {

    private final int code;

    private final String name;

    private final String displayText;

    public EnumDelegate(int code, String name, String displayText) {
        this.code = code;
        this.name = name;
        this.displayText = displayText;
    }

    @Override
    public int getCode() {
        return code;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayText() {
        return displayText;
    }
}