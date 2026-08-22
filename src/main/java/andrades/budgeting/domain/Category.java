package andrades.budgeting.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum Category {
    @JsonProperty("GROCERIES")
    GROCERIES,

    @JsonProperty("BEAUTY")
    BEAUTY,

    @JsonProperty("PHARMA")
    PHARMA,

    @JsonProperty("FURNITURE")
    FURNITURE,

    @JsonProperty("AUTO")
    AUTO
}
