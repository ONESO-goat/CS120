
import database.Database;
import helpers.DataTypes;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import models.*;
import services.*;





public class Main{


    public static UserService userService = new UserService();
    public static AccountServices accountService = new AccountServices();
    public static IpoAndCompanyServices ICService = new IpoAndCompanyServices();
    private static List<Company> companies = new ArrayList<>();

    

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
        while (true){
            p("1. deposit \n2.withdraw");
            p("(press 0 to go back)");
            int depositOrWithdraw = scnr.nextInt();

            if (depositOrWithdraw == 0){ break; }
            
            if (depositOrWithdraw != 1 && depositOrWithdraw != 2){ 
                p("invalid option"); 
                continue; 
            }

            p("How much?");
            BigDecimal amount = new BigDecimal(scnr.nextFloat());
            if (depositOrWithdraw == 1){ // 1 == option 1 (deposit)
                user.getAccount().deposit(amount);
            } else {
                user.getAccount().withdraw(amount);
            }
        }
                        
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
        boolean isBuying;

        while (true) { 
            
           try {    
                
                p("1. buy \n2.sell");
                p("3. account");
                p("(ctrl + c to leave)");
                int buyingOrSellOption = scnr.nextInt();
                if (buyingOrSellOption == 3){
                    accountLoop(user, scnr);
                }
 
                if (buyingOrSellOption != 1 && buyingOrSellOption != 2){
                    p("Invalid option");
                    continue;
                }

                isBuying = buyingOrSellOption == 1;

                displayCompanies();
                companyChoice = scnr.nextInt();
                Company company = companies.get(companyChoice);

                if (companyChoice < companies.size()){
                    p("How many?");
                    int amount = scnr.nextInt();

                    if (isBuying){
                        ICService.buy(user.getId(), company.getCompanyIpo(), amount, db);
                    } else {
                        ICService.sell(user.getId(), company.getCompanyIpo(), amount, db);
                    }

                } else {
                    p("Invalid option");
                }

            } catch (Exception ex){
                System.out.printf("Something happened: %s%n", ex.toString());
            }
            
        }
    }


    public static void main(String[] args) throws IOException {
        program();
    }


}
