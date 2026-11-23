package services;

import database.Database;
import helpers.DataTypes;
import helpers.ReportType;
import java.io.IOException;
import models.Account;
import models.User;
import models.Report;

public class UserService {
    public User createUser(
        final int id,
        final String username,
        final String password,
        final boolean special,
        Database db
    ) throws IOException {

        if (db == null){
            throw new IllegalArgumentException("500: db is not found");
        }

        String usernameStrip = username.strip();
        String passwordStrip = password.strip();

        if (id < 1 || usernameStrip.isBlank() || passwordStrip.isBlank()){
            throw new IllegalArgumentException("400: Invalid user data.");
        }

        User user = new User(id, usernameStrip, passwordStrip); // throws an error if the user info is invalid
        
        Report reportingSystem = new Report();
        if (special){
            reportingSystem.newUserSpecial(user);
        } else{
            reportingSystem.createReport(user, ReportType.NEW, null, 0);
        }

        // creating the users account
        AccountServices ac = new AccountServices();
        Account account = ac.createAccount(id, user);
        user.setAccount(account);

        db.addOrUpdateObject(DataTypes.USER, id, user);
        db.addOrUpdateObject(DataTypes.ACCOUNT, account.getId(), account);

        return user;
    }
}
