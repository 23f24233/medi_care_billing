package om.medicare.billing;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.Scanner;

/*
 * Task 4 utility program
 * using arraylist for storing patients
 */
public class PatientDirectoryApp {

    static class LocalPatient {
        String pid;
        String pname;

        public LocalPatient(String i, String n) {
            pid = i;
            pname = n;
        }

        @Override
        public String toString() {
            return "id=" + pid + " name=" + pname;
        }
    }

    public static void main(String[] args) {

        ArrayList<LocalPatient> pList = new ArrayList<>();
        Scanner sc = new Scanner(System.in);

        int opt;

        do {

            System.out.println();
            System.out.println("Menu:");
            System.out.println("1 Add patient");
            System.out.println("2 Remove patient");
            System.out.println("3 Show patients");
            System.out.println("4 Exit");
            System.out.print("Choice: ");

            opt = sc.nextInt();
            sc.nextLine(); // remove extra line

            if (opt == 1) {

                System.out.print("Enter id: ");
                String idd = sc.nextLine();

                System.out.print("Enter name: ");
                String nm = sc.nextLine();

                pList.add(new LocalPatient(idd, nm));
                System.out.println("Added");

            } else if (opt == 2) {

                System.out.print("Enter id to remove: ");
                String rid = sc.nextLine();

                boolean ok = pList.removeIf(p -> p.pid.equalsIgnoreCase(rid));

                if (ok) {
                    System.out.println("Removed");
                } else {
                    System.out.println("Not found");
                }

            } else if (opt == 3) {

                System.out.println("Patient list:");

                if (pList.isEmpty()) {
                    System.out.println("No data");
                } else {
                    Iterator<LocalPatient> it = pList.iterator();
                    while (it.hasNext()) {
                        System.out.println(it.next());
                    }
                }

            } else if (opt == 4) {

                System.out.println("Exit");

            } else {

                System.out.println("Wrong input");

            }

        } while (opt != 4);

        sc.close();
    }
}
