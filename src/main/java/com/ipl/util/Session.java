package com.ipl.util;

import com.ipl.model.Tournament;
import com.ipl.model.User;

public class Session {
    private static User currentUser;
    private static Tournament currentTournament;

    public static User getCurrentUser() { return currentUser; }
    public static void setCurrentUser(User u) { currentUser = u; }
    public static Tournament getCurrentTournament() { return currentTournament; }
    public static void setCurrentTournament(Tournament t) { currentTournament = t; }
    public static void clear() { currentUser = null; currentTournament = null; }
}
