package io.github.opstrue.contract.enums;

import io.github.opstrue.core.registry.Named;

/**
 * An enum constant carrying a numeric code, a stable name and a display text.
 * The name is the JSON-facing identifier; the code is the database-facing value.
 */
public interface CommonEnum extends Named {

    int getCode();

    String getDisplayText();
}