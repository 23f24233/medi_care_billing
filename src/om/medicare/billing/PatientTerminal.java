package om.medicare.billing;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

// task 2 client side program
// this program take input from user and send to server
public class PatientTerminal {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("medicare billing terminal");

        // taking patient id
        System.out.print("enter patient id ");
        String pId = sc.nextLine();

        // simple check
        if (pId.trim().length() == 0) {
            System.out.println("id is empty cant continue");
            return;
        }

        // date input
        System.out.print("enter visit date yyyy-mm-dd ");
        String vDate = sc.nextLine();

        // patient type selection
        System.out.println("patient type");
        System.out.println("1 outpatient");
        System.out.println("2 inpatient");
        System.out.println("3 emergency");
        System.out.print("select one ");

        int t = sc.nextInt();

        String pType = "Outpatient";
        if (t == 2) {
            pType = "Inpatient";
        }
        if (t == 3) {
            pType = "Emergency";
        }

        sc.nextLine(); // clear input buffer

        // service code
        System.out.print("enter service code ");
        String sCode = sc.nextLine();

        // networking part
        // using thread so program dont hang
        String finalType = pType;

        Thread th = new Thread(() -> {

            try (
                Socket sock = new Socket("localhost", 9999);
                DataInputStream in = new DataInputStream(sock.getInputStream());
                DataOutputStream out = new DataOutputStream(sock.getOutputStream())
            ) {

                // sending data to server
                out.writeUTF(pId);
                out.writeUTF(vDate);
                out.writeUTF(finalType);
                out.writeUTF(sCode);

                // getting response
                String stat = in.readUTF();

                if (stat.equals("SUCCESS")) {

                    double base = in.readDouble();
                    String plan = in.readUTF();
                    double disAmt = in.readDouble();
                    double flatDis = in.readDouble();
                    double extra = in.readDouble();
                    double total = in.readDouble();

                    // printing bill
                    System.out.println();
                    System.out.println("bill details");
                    System.out.println("patient id " + pId);
                    System.out.println("insurance plan " + plan);
                    System.out.println("base fee " + base);
                    System.out.println("discount " + disAmt + " and " + flatDis);
                    System.out.println("extra charge " + extra + " type " + finalType);
                    System.out.println("total bill = " + total);

                } else {

                    System.out.println("server msg " + stat);
                }

            } catch (IOException e) {

                System.out.println("error connecting to server");
            }

        });

        th.start();
    }
}
