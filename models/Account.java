package models;
import java.math.BigDecimal;
import java.time.LocalDate;

public class Account{


    private final int id;

    private final LocalDate createdAtDate = LocalDate.now();

    private Bank externalBank = null;

    private BigDecimal balance = BigDecimal.ZERO;

    private final int ownerId;


    public Account(
        final int accountId,
        final int accountOwnerId,
        final BigDecimal startingAmount
    ) 
    {  
        if (startingAmount.compareTo(new BigDecimal("5")) > 0){
            throw new IllegalArgumentException("Invalid starting amount for new account.");
        }

        this.id = accountId;
        this.ownerId = accountOwnerId;
        this.balance = startingAmount;

    }


    // GETS
    public int getId(){return this.id;}
    public BigDecimal getBalance(){return this.balance;}
    public LocalDate getAddedDate(){return this.createdAtDate;}
    public int getOwnerId(){return this.ownerId;}

    // SETS
    public void setBank(Bank newBank){ this.externalBank = newBank; }
    


    // Methods

    // public boolean sendBalanceToBank(BigDecimal amount){
    //      if (amount.compareTo(BigDecimal.ZERO) < 0) {
    //         System.out.println("BANK IS NONE");
    //         return false;
    //     }

    //     this.externalBank.deposit(amount);
    //     withdraw(amount);
    //     return true;
    // }

    public boolean withdrawFromBank(final BigDecimal removedAmount){
        if (externalBank == null || removedAmount.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("BANK IS NONE");
            return false;
        }
        
        this.externalBank.withdraw(removedAmount);
        deposit(removedAmount);

        return true;
    }

    public boolean depositIntoBank(final BigDecimal gainedAmount){

         if (this.externalBank == null){
            System.out.println("BANK IS NONE");
            return false;
        }

        if (gainedAmount.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        withdraw(gainedAmount);
        this.externalBank.deposit(gainedAmount);
        
        return true;
    }

    public boolean withdraw(final BigDecimal removedAmount){
        if (this.externalBank == null){
            System.out.println("BANK IS NOT SET");
            return false;
        }

        if (this.balance.compareTo(removedAmount) < 0 || removedAmount.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }
      
        this.balance = this.balance.subtract(removedAmount);

        return true;
    }

    public boolean deposit(final BigDecimal gainedAmount){
        if (this.externalBank == null){
            System.out.println("BANK IS NOT SET");
            return false;
        }
        
        if (gainedAmount.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        this.balance = this.balance.add(gainedAmount);
        
        return true;
    }

    public String accountDetails(){
        return String.format(
            "id: %d %nOwner id: %d %nCurrent balance: %.2f%nCreation date: %s", 
            this.id, this.ownerId, this.balance, this.createdAtDate.toString()
        );
       
    }

    
}