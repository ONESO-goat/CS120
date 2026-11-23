package models;

import java.io.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import helpers.ReportType;

/*
    This class stores the User's recent activity, then stores that info into a file then sends it back.
    This works same as banking apps that send monthly reports 
*/
public class Report {
    final File path = new File("event_files");
    
    final String brackets = "=".repeat(10);
    final Map<ReportType,String> reportingTypes = new HashMap<>(Map.of(
    //    subject     (%<date>)                 
        ReportType.NEW, "(%s) Welcome to the market %s!",
        ReportType.BUY, "(%s) Bought %.2f shares of %s",
        ReportType.SELL, "(%s) Sold %.2f shares of %s"

    ));



    public boolean newUserSpecial(User user) throws IOException{
        if (!this.path.exists() && !this.path.mkdirs()) {
            return false; // Folder couldn't be created
        }
        LocalDate todaysDate = LocalDate.now();
        String report = String.format(
            "(%s) Hello %s! Thank you for trying this amazing market platform. As a thank you gift, you will be given $5!",
            todaysDate.toString(), user.getUsername()
        );
        return saveReport(user, report);
    }


    public boolean createReport(User user, ReportType type, IPO ipo, double amount) throws IOException{
        if (!this.path.exists()){
            path.mkdirs();
        }
        final String reportTemplate = reportingTypes.get(type);
        final LocalDate date = LocalDate.now();
        String report;

        if (type == ReportType.NEW){
            report = String.format(
                reportTemplate, date, user.getUsername()
            );
        } else{
            report = String.format(
                reportTemplate, date, amount, ipo.getIpoName()
            );
        }

        return saveReport(user, report); // returns true if saved. returns false if the report was not saved.
    }

    private boolean saveReport(User user, String details) throws IOException{
        if (!this.path.exists() && !this.path.mkdirs()) {
            return false; // Folder couldn't be created
        }

        LocalDate todaysDate = LocalDate.now();

        final String fileName = String.format("%s%d_report.txt", user.getUsername(), user.getId());
        File file = new File(this.path, fileName); 


        FileOutputStream fileStream = new FileOutputStream(file, true);
        PrintWriter writer = new PrintWriter(fileStream);

        String content = String.format("%s%n%s: %s%n%s", 
            this.brackets, 
            todaysDate.toString(), 
            details, 
            this.brackets
        );
        writer.println(content);

        writer.close();
        fileStream.close();
        return true;   
    }

    private boolean saveReport(Company company, String details) throws IOException{
        if (!this.path.exists() && !this.path.mkdirs()) {
            return false; // Folder couldn't be created
        }

        LocalDate todaysDate = LocalDate.now();

        final String fileName = String.format("%s%d_report.txt", company.getName(), company.getId());

        FileOutputStream fileStream = new FileOutputStream(fileName, true);
        PrintWriter writer = new PrintWriter(fileStream);
        
        String content = String.format("%s%n%s: %s%n%s", this.brackets, todaysDate.toString(), details, this,brackets);
        writer.println(content);

        writer.close();
        fileStream.close();
        return true;   
    }

    
}
