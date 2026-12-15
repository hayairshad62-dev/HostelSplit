HOSTELSPLIT - USER-INPUT-BASED JAVA PROJECT
===========================================

All key project details are entered at runtime:
- Number and names of roommates
- Number of days to track
- Number of expenses
- Each expense in PAID:amount:NAME:DESCRIPTION format
- Day number for each expense
- Number of late days
- Each roommate's rent, mess fee, and discount

Compile from the HostelSplit_UserInput folder:

    javac -d out $(find src -name "*.java")

Run:

    java -cp out com.hostel.Main

Windows Command Prompt compile:

    javac -d out src\com\hostel\Main.java src\com\hostel\room\*.java src\com\hostel\expense\*.java src\com\hostel\settle\*.java src\com\hostel\exception\*.java

Then run:

    java -cp out com.hostel.Main

Example expense input:

    PAID:450:RAHUL:BIRYANI

Note: The settlement uses equal sharing of all recorded expenses.
The late-payment penalty is demonstrated as Rs. 50 per late day.
