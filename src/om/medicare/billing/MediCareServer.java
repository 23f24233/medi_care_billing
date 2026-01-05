package om.medicare.billing;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.Date;

/*
 * Task 3 Server Program
 * This server take data from client and calculate bill
 * and also store bill in database
 * Multi thread so many clients can connect same time
 */
public class MediCareServer {

    // server port number 
    private static final int serverPortNo = 9999;

    public static void main(String[] args) {

        System.out.println("Server is starting now...");
        System.out.println("Port number is : " + serverPortNo);

        try (ServerSocket ss = new ServerSocket(serverPortNo)) {

            // server always running
            while (true) {

                // waiting for client
                Socket cltSocket = ss.accept();
                System.out.println("Client connected from : " + cltSocket.getInetAddress());

                // create new thread for client
                ClientHandler ch = new ClientHandler(cltSocket);
                Thread th = new Thread(ch);
                th.start();
            }

        } catch (IOException ex) {
            System.out.println("Some server error happened");
            System.out.println(ex.getMessage());
        }
    }
}

/*
 * This class handle one client
 * Runnable is used for threading
 */
class ClientHandler implements Runnable {

    private Socket sock;

    // database info (hard coded for now)
    private final String dbUrl = "jdbc:derby://localhost:1527/medicare";
    private final String dbUser = "app";
    private final String dbPass = "app";

    public ClientHandler(Socket s) {
        this.sock = s;
    }

    @Override
    public void run() {

        try (
            // input and output stream
            DataInputStream in = new DataInputStream(sock.getInputStream());
            DataOutputStream out = new DataOutputStream(sock.getOutputStream());

            // database connection
            Connection con = DriverManager.getConnection(dbUrl, dbUser, dbPass)
        ) {

            // reading data from client side
            String pId = in.readUTF();
            String vDate = in.readUTF(); // yyyy-mm-dd format
            String pType = in.readUTF();
            String sCode = in.readUTF();

            System.out.println("Bill calculation started for patient id : " + pId);

            // default insurance plan if not found
            String insPlan = "Basic";

            // sql to check patient insurance
            String sqlCheck = "SELECT INSURANCE_PLAN FROM PATIENT WHERE PATIENT_ID = ?";

            try (PreparedStatement pst = con.prepareStatement(sqlCheck)) {

                pst.setString(1, pId);
                ResultSet rs = pst.executeQuery();

                if (rs.next()) {
                    insPlan = rs.getString("INSURANCE_PLAN");
                } else {
                    out.writeUTF("ERROR: Patient not exist");
                    return; // stop further work
                }
            }

            // getting pricing values from PricingRules class
            double baseAmt = PricingRules.getBaseFee(sCode);
            double insPercent = PricingRules.getInsuranceDiscountPercent(insPlan);
            double insFlat = PricingRules.getInsuranceFlatDiscount(insPlan);
            double pSurcharge = PricingRules.getPatientTypeSurcharge(pType);

            // calculate insurance discount
            double afterIns = (baseAmt - (baseAmt * insPercent)) - insFlat;

            // avoid minus value
            if (afterIns < 0) {
                afterIns = 0;
            }

            // adding surcharge if emergency etc
            double finalAmt = afterIns + (afterIns * pSurcharge);

            // insert bill into database
            String sqlInsert = "INSERT INTO PATIENTBILL (PATIENT_ID, VISIT_DATE, BILL_AMOUNT) VALUES (?, ?, ?)";

            try (PreparedStatement pst2 = con.prepareStatement(sqlInsert)) {

                pst2.setString(1, pId);
                pst2.setDate(2, java.sql.Date.valueOf(vDate));
                pst2.setDouble(3, finalAmt);
                pst2.executeUpdate();

                System.out.println("Bill inserted in DB successfully");
            }

            // sending data back to client
            out.writeUTF("SUCCESS");
            out.writeDouble(baseAmt);
            out.writeUTF(insPlan);
            out.writeDouble(baseAmt * insPercent); // insurance percent discount
            out.writeDouble(insFlat);              // flat discount
            out.writeDouble(finalAmt - afterIns); // extra charges
            out.writeDouble(finalAmt);             // total bill

            System.out.println("Bill sent to client");

        } catch (SQLException | IOException e) {
            System.out.println("Error while handling client");
            System.out.println(e.getMessage());
            e.printStackTrace();
        } finally {

            // closing socket manually just in case
            try {
                sock.close();
            } catch (IOException e) {
                // ignore close error
            }
        }
    }
}
