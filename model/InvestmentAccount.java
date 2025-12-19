package model;

import exception.InvalidAmountException;
import java.math.BigDecimal;

public class InvestmentAccount extends Account {
    public InvestmentAccount(){
        super();
    }

    public void deposit(BigDecimal amount) throws InvalidAmountException{
        validatePositive(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) throws InvalidAmountException{
        validatePositive(amount);
        if (balance.compareTo(amount)<0){
            throw new InvalidAmountException("Insufficient funds");
        }
        balance = balance.subtract(amount);
    }

    private void validatePositive(BigDecimal amount) throws InvalidAmountException{
        if (amount == null){
            throw new InvalidAmountException("Amount cannot be null");
        }
        if (amount.compareTo(BigDecimal.ZERO)<=0){
            throw new InvalidAmountException("Amount must be positive");
        }
    }
    
}
