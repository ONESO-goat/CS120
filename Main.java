
import database.Database;
import helpers.DataTypes;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;
import models.*;
import services.*;





public class Main{


    public static UserService userService = new UserService();
    public static AccountServices accountService = new AccountServices();
    public static IpoAndCompanyServices ICService = new IpoAndCompanyServices();
    final private static List<Company> companies = new ArrayList<>();

    

    public static void p(String d){
        System.out.println(d);
    }


    public static Database initializeDatabase(int howMany){
        int id;
       
        Database db = new Database();


        // create companies

        String companyName;
        String ipoName;
        BigDecimal startingPrice = new BigDecimal("10");
        long howManyShares = 1000;

        for (id = 1; id <= howMany; id++){
            companyName = String.format("company_test%d", id);
            Company company = ICService.createCompany(id, companyName);
            
            ipoName = String.format("%s_ipo", companyName);
            db.addOrUpdateObject(DataTypes.COMPANY, id, company);

            ICService.releaseIPO(
                company, id, ipoName, startingPrice, howManyShares, db
            );
            

            companies.add(company);
        }

        return db;
    }

    
    public static void buyOrSellScreen(int choice){

    }

    public static void displayCompanies(){
        for (int i = 0; i <  companies.size(); i++){
            Company company = companies.get(i);
            p(String.format("%d: %s", i+1, company.getName()));
        }
    }

    public static void accountLoop(User user, Scanner scnr){
        createSpace();
        while (true){
            try{
                p("1. deposit \n2.withdraw");
                p("(press 0 to go back)");
                
                int depositOrWithdraw = scnr.nextInt();

                if (depositOrWithdraw == 0){ break; }
                
                else if (depositOrWithdraw != 1 && depositOrWithdraw != 2){ 
                    p("Invalid option"); 
                    continue; 
                }

                p("How much?");
                BigDecimal amount = new BigDecimal(scnr.nextFloat());
                if (depositOrWithdraw == 1){ // 1 == option 1 (deposit)
                    user.getAccount().deposit(amount);
                } else {
                    user.getAccount().withdraw(amount);
                }
            } catch (Exception ex){
                System.out.printf("Something happened: %s%n", ex.toString());
            }
        }
        scnr.nextLine();
                        
    }   

    public static void program() throws IOException {
        Database db = initializeDatabase(3);



        Scanner scnr = new Scanner(System.in);

        System.out.println("what is your username?");
        String username = scnr.nextLine();

        System.out.println("what is your password?");
        String password = scnr.nextLine();

        User user = userService.createUser(1, username, password, true, db);

        int companyChoice;
        int amount;
        boolean isBuying;
        int buyingOrSellOption;
        Company company;
        Shares userShares;
        BigDecimal costPerShare;
        IPO ipo;
        
        // setting up fake bank to allow deposits and withdraws. Additionally, allow the user to buy/sell stock
        Bank fakeBank = new Bank(
            1, 
            "julius_union", 
            1234, 
            new BigDecimal("100000000")
        );
        
        user.getAccount().setBank(fakeBank);

        while (true) { 
            createSpace();
            
            try {    

                p("1. buy \n2.sell");
                p("3. account");
                p("(ctrl + c to leave)");
                
                try{
                    buyingOrSellOption = scnr.nextInt();
                } catch (InputMismatchException ex){
                    scnr.nextLine();
                    continue;
                }
                
                if (buyingOrSellOption == 3){
                    accountLoop(user, scnr);
                    continue;
                }
 
                if (buyingOrSellOption != 1 && buyingOrSellOption != 2){
                    p("Invalid option");
                    continue;
                }

                isBuying = buyingOrSellOption == 1;
                
                // this is just to make the terminal clear and clean
                createSpace();

                // display the available companies
                displayCompanies();

                companyChoice = scnr.nextInt();

                // getting the company by id in current array
                company = companies.get(companyChoice);
                ipo = company.getCompanyIpo();
                
                costPerShare = ipo.getPricePerShare();
                if (companyChoice < companies.size()){
                    

                    p("current balance: "+user.getAccount().getBalance().toString());
                    System.out.print("IPO share cost: "+costPerShare.toString()+" ");

                    userShares = db.getUserShares(user.getId(), ipo);
                    
                    if (userShares == null){
                        System.out.println("Amount held: 0");
                    } else {
                        System.out.println("Amount held: "+userShares.getAmountHeld());
                    }

                    System.out.print("How many shares?: ");
                    amount = scnr.nextInt();

                    if (isBuying){
                        ICService.buy(user.getId(), ipo, amount, db);
                    } else {
                        ICService.sell(user.getId(), ipo, amount, db);
                    }

                } else {
                    p("Invalid option");
                }

            } catch (Exception ex){
                System.out.printf("Something happened: %s%n", ex.toString());
            }
            
        }
    }

    private static void createSpace(){ System.out.print("\n".repeat(10)); }


    public static void main(String[] args) throws IOException {
        program();
    }


}
