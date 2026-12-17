public abstract class Account {                        // abstract: only StudentAccount and AdminAccount are real accounts
    private final String id;                           // login ID, e.g. st20329106
    private final String name;                         // display name
    private final String password;                     // stored privately: no getter, so other classes can't read it

    protected Account(String id, String name, String password) {  // protected: only subclasses call this
        this.id = id;                                  // store the ID
        this.name = name;                              // store the name
        this.password = password;                      // store the password
    }                                                  // end of constructor

    public String getId() { return id; }               // getter for the ID
    public String getName() { return name; }           // getter for the name

    public boolean passwordMatches(String attempt) {   // the only way to use the password: compare, never reveal
        return password.equals(attempt);               // true only if the text is identical
    }                                                  // end of passwordMatches

    public abstract String getRole();                  // each subclass names its own role (polymorphism)

    public String toCsvLine() {                        // the row written to account.csv
        return id + "," + name + "," + password + "," + getRole();  // ID, Name, Password, Type
    }                                                  // end of toCsvLine
}                                                      // end of the class