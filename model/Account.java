package model;

import java.math.BigDecimal;

public abstract class Account {
    protected BigDecimal balance;

    protected Account(){
        this.balance = BigDecimal.ZERO;
    }

    public BigDecimal getBalance(){
        return balance;
    }

    protected void setBalance(BigDecimal newBalance){
        this.balance = newBalance;
    }
    
}
