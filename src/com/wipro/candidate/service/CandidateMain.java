package com.wipro.candidate.service;

import java.util.ArrayList;
import java.util.Scanner;
import com.wipro.candidate.bean.CandidateBean;
import com.wipro.candidate.dao.CandidateDAO;
import com.wipro.candidate.util.WrongDataException;
import com.wipro.candidate.util.SubjectNotAttemptedException;

public class CandidateMain {

    // --- 1. Business Logic: Add Candidate (Tests 1, 2, 3, 4, 5, 6) ---
    public String addCandidate(CandidateBean candBean) {
        try {
            // Test 1: Test for Null Value for CandidateBean
            if (candBean == null) {
                throw new WrongDataException(); // Returns "Data Incorrect"
            }

            // Test Case (Previous): Specific Subject Not Attempted Check (M1=0, M2=0, M3=0)
            // Note: Per the requirement, a score of 0 should trigger the 'not attempted' message
            if (candBean.getM1() == 0) {
                throw new SubjectNotAttemptedException("subject 1 not attempted");
            } else if (candBean.getM2() == 0) {
                throw new SubjectNotAttemptedException("subject 2 not attempted");
            } else if (candBean.getM3() == 0) {
                throw new SubjectNotAttemptedException("subject 3 not attempted");
            }
            
            String name = candBean.getName();

            // Test 2 & 3: Test for Candidate Name to be Empty/Null or less than 2 characters
            if (name == null || name.trim().isEmpty() || name.length() < 2) {
                throw new WrongDataException(); // Returns "Data Incorrect"
            }
            
            // Test 4: Test for Invalid range of Marks
            // Note: Since we checked for 0 above, this now correctly checks for < 0 or > 100
            if (candBean.getM1() < 0 || candBean.getM1() > 100 || 
                candBean.getM2() < 0 || candBean.getM2() > 100 ||
                candBean.getM3() < 0 || candBean.getM3() > 100) {
                throw new WrongDataException(); // Returns "Data Incorrect"
            }

            CandidateDAO dao = new CandidateDAO();

            // Test 5: Test for correct CandidateId generation (Logic is in DAO)
            String generatedId = dao.generateCandidateId(candBean.getName());
            if (generatedId == null || generatedId.isEmpty()) return "Error"; // Fallback for DB failure
            candBean.setId(generatedId);

            // Test 6: Test for checking correct computation of PASS, FAIL and grade
            int total = candBean.getM1() + candBean.getM2() + candBean.getM3();
            if (total >= 240) {
                candBean.setResult("PASS");
                candBean.setGrade("Distinction");
            } else if (total >= 180) {
                candBean.setResult("PASS");
                candBean.setGrade("First Class");
            } else if (total >= 150) {
                candBean.setResult("PASS");
                candBean.setGrade("Second Class");
            } else if (total >= 105) {
                candBean.setResult("PASS");
                candBean.setGrade("Third Class");
            } else {
                candBean.setResult("FAIL");
                candBean.setGrade("No Grade");
            }

            // Save to Database
            String dbStatus = dao.addCandidate(candBean);

            if ("SUCCESS".equals(dbStatus)) {
                return candBean.getId() + ":" + candBean.getResult();
            } else {
                return "FAIL";
            }

        } catch (WrongDataException e) {
            return e.toString(); // Returns "Data Incorrect" for Tests 1, 2, 3, 4
        } catch (SubjectNotAttemptedException e) {
            return e.toString(); // Returns "subject X not attempted"
        }
    }

    // --- 2. Business Logic: Display (Tests 7, 8) ---
    public ArrayList<CandidateBean> displayAll(String criteria) {
        try {
            // Check for valid criteria
            if ("PASS".equalsIgnoreCase(criteria) || "FAIL".equalsIgnoreCase(criteria) || "ALL".equalsIgnoreCase(criteria)) {
                // Test 8: Test the number of records retrieved (Logic is in DAO)
                // Test 7: Test for null value generation (DAO returns null if no records found)
                return new CandidateDAO().getByResult(criteria);
            } else {
                // Should return null for invalid criteria
                throw new WrongDataException(); 
            }
        } catch (WrongDataException e) {
            return null; // The service layer should return null on invalid input/criteria
        }
    }

    // --- 3. MAIN Execution ---
    public static void main(String[] args) {
        CandidateMain service = new CandidateMain();
        Scanner sc = new Scanner(System.in);
        int choice = 0;

        System.out.println("--- CANDIDATE MANAGEMENT SYSTEM ---");

        do {
            System.out.println("\n1. Add Candidate\n2. Display Candidates\n3. Exit");
            System.out.print("Enter your choice: ");
            
            if (sc.hasNextInt()) {
                choice = sc.nextInt();
            } else {
                sc.next(); 
                continue;
            }

            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter name: ");
                        // sc.next() reads one token (word)
                        String name = sc.next();
                        System.out.print("Enter marks 1: ");
                        int m1 = sc.nextInt();
                        System.out.print("Enter marks 2: ");
                        int m2 = sc.nextInt();
                        System.out.print("Enter marks 3: ");
                        int m3 = sc.nextInt();

                        CandidateBean cb = new CandidateBean();
                        cb.setName(name);
                        cb.setM1(m1);
                        cb.setM2(m2);
                        cb.setM3(m3);

                        String output = service.addCandidate(cb);
                        System.out.println("Output: " + output);
                    } catch (Exception e) {
                        System.out.println("Input error occurred. Clearing buffer.");
                        sc.nextLine();
                    }
                    break;

                case 2:
                    System.out.print("Criteria (ALL/PASS/FAIL/INVALID_CRITERIA): ");
                    String crit = sc.next();
                    ArrayList<CandidateBean> list = service.displayAll(crit);
                    
                    if (list != null) {
                        System.out.println("Retrieved " + list.size() + " records.");
                        for (CandidateBean b : list) System.out.println(b);
                    } else {
                        // This path satisfies Test 7 for invalid criteria or no records found
                        System.out.println("No records found or Invalid Criteria provided.");
                    }
                    break;
                case 3:
                    System.out.println("Exiting.");
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        } while (choice != 3);
        sc.close();
    }
}