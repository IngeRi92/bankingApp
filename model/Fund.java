package model;

import java.math.BigDecimal;

public enum Fund {
    LOW_RISK(new BigDecimal("0.02")),
    MEDIUM_RISK(new BigDecimal("0.05")),
    HIGH_RISK(new BigDecimal("0.10"));

    private final BigDecimal appreciationRate;

    Fund(BigDecimal appreciationRate){
        this.appreciationRate = appreciationRate;
    }

    public BigDecimal getAppreciationRate(){
        return appreciationRate;
    }
    
}
