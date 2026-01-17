public class AgroSmart {
    public static void main(String[] args) {
        Database.Connection.initialize();
        new Interfaces.AuthInterface().setVisible(true);
    }
}
