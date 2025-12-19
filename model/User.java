package model;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

public class User {
    private final String name;
    private BigDecimal cash;
    private final SavingsAccount savingsAccount;
    private final InvestmentAccount investmentAccount;
    private final Map<Fund, BigDecimal> fundHoldings;

    public User(String name){
        this.name = name;
        this.cash = new BigDecimal("1000");
        this.savingsAccount = new SavingsAccount();
        this.investmentAccount = new InvestmentAccount();
        this.fundHoldings = new EnumMap<>(Fund.class);
        for(Fund fund:Fund.values()){
            fundHoldings.put(fund, BigDecimal.ZERO);
        }
    }
    public String getName(){
        return name;
    }
    public BigDecimal getCash(){
        return cash;
    }
    public void setCash(BigDecimal cash){
        this.cash=cash;
    }
    public SavingsAccount getSavingsAccount(){
        return savingsAccount;
    }
    public InvestmentAccount getInvestmentAccount(){
        return investmentAccount;
    }
    public BigDecimal getFundBalance(Fund fund){
        return fundHoldings.get(fund);
    }
    public void setFundBalance(Fund fund, BigDecimal amount){
        fundHoldings.put(fund,amount);
    }
    public void applyGrowthOnView(){
        applySavingsInterest();
        applyFundAppreciation();
    }
    private void applySavingsInterest(){
        savingsAccount.applyInterest(new BigDecimal("0.01"));
    }

    private void applyFundAppreciation(){
        for(Fund fund : Fund.values()){
            BigDecimal current = fundHoldings.get(fund);
            if(current.compareTo(BigDecimal.ZERO)>0){
                BigDecimal gain = current.multiply(fund.getAppreciationRate());
                fundHoldings.put(fund, current.add(gain));
            }
        }
    }
}
