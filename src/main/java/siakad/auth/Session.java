package siakad.auth;

import siakad.model.Users;

public class Session {
    private static Users currentUser;
    
    public static void Login(Users user){
        currentUser = user;
    }
    
    public static void Logout(){
        currentUser = null;
    }
    
    public static Users getCurrentUsers(){
        return currentUser;
    }
}
