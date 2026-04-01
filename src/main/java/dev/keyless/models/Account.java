package dev.keyless.models;

public class Account {

    private String playerName;
    private String uuid;
    private String hashedPassword;
    private String email;
    private AccountType type;
    private boolean locked;
    private long registeredAt;
    private long lastLogin;
    private String lastIp;

    public Account() {}

    public Account(String playerName, String uuid, String hashedPassword,
                   String email, AccountType type) {
        this.playerName = playerName;
        this.uuid       = uuid;
        this.hashedPassword = hashedPassword;
        this.email      = email;
        this.type       = type;
        this.locked     = false;
        this.registeredAt = System.currentTimeMillis();
        this.lastLogin  = -1;
        this.lastIp     = "";
    }

    public enum AccountType { CRACKED, PREMIUM }

    public String getPlayerName()       { return playerName; }
    public void setPlayerName(String v) { this.playerName = v; }

    public String getUuid()             { return uuid; }
    public void setUuid(String v)       { this.uuid = v; }

    public String getHashedPassword()          { return hashedPassword; }
    public void setHashedPassword(String v)    { this.hashedPassword = v; }

    public String getEmail()            { return email; }
    public void setEmail(String v)      { this.email = v; }

    public AccountType getType()        { return type; }
    public void setType(AccountType v)  { this.type = v; }

    public boolean isLocked()           { return locked; }
    public void setLocked(boolean v)    { this.locked = v; }

    public long getRegisteredAt()       { return registeredAt; }
    public void setRegisteredAt(long v) { this.registeredAt = v; }

    public long getLastLogin()          { return lastLogin; }
    public void setLastLogin(long v)    { this.lastLogin = v; }

    public String getLastIp()           { return lastIp; }
    public void setLastIp(String v)     { this.lastIp = v; }

    public boolean isPremium() { return type == AccountType.PREMIUM; }
}
