PROJECT :- AdmitFlow Phase 1: Applications, Eligibility and Allotment Built for Vidyanidhi Institute of Engineering
VERSION :- v1.0.0 

TECH STACK :- Java 21, Spring boot 3, React 18, Typescript, PostreSQL, Docker, JUnit 5 

TEAM :- 1. Dimpal Sharma
        2. Sanjana More
        3. Anjali Kumari
        4. Nisha kumari

FEATURES ADDED IN RELEASE 1.0 :-
    - Online application form where students can register, choose up to 5 branches, and upload documents.
    - Staff verification screen where office clerks can verify or reject documents with a reason shown to the student.
    - Admission rules with JUnit 5 tests covering :
         1. Merit ranking by MHT-CET percentile
         2. Tie-breaker rule (Maths percentile, then Physics percentile then older student)
         3. Seat allotment 
         4. Document eligibility check by category
         5. TFWS eligibility (family income up to 8 lakh)
         6. Acceptance deadline
    - Merit list and seat allotment rounds with principal approval before results are shown to students.
    - Status page where students can see their rank, allotted seat, and reason for each branch preference.
    - Data loader for last year's 2026 Excel file with a row report.

2026 DATA LOAD SUMMARY :-
    - Total rows in file : 1866
    - Unique applications loaded : 1840
    - Duplicate rows skipped : 26
    - Rows with missing CET percentile : 51
    - Running the load twice does not create duplicate records.

NOT INCLUDED IN v1.0.0 :-
    - CAP rounds (handeled by the state)
    - Online fee payment (fees are paid at the bank; only the receipt number is saved)
    - Hostel allotment and exams/attendence     