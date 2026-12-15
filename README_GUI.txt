HOSTELSPLIT - RABBIT THEMED GUI VERSION

This is a NEW project ZIP. It includes the original HostelSplit Java backend source files unchanged, plus a Java Swing graphical user interface.

HOW TO RUN (Windows)
1. Extract this ZIP completely.
2. Open the extracted HostelSplit_UserInput folder.
3. Double-click Run_HostelSplit_GUI.bat.
   Or open PowerShell in this folder and run:
      .\Run_HostelSplit_GUI.bat

The first page is the welcome/loading-style page. The next pages collect roommate names, tracking days, expenses, day numbers, late days, and monthly rent/mess/discount details. The result page displays the output produced by the original com.hostel.Main backend.

IMPORTANT BACKEND NOTE
- The original backend files in src/com/hostel (including Main.java and all room, expense, settle, and exception classes) are included unchanged.
- The GUI passes the same input format to that original Main program rather than replacing its expense calculations or settlement logic.
- The original backend accepts PAID:amount:NAME:DESCRIPTION only. The GUI therefore marks each entered expense as PAID, exactly as the backend expects.
- Multithreading remains in the original RoommateExpenseThread and SettlementNotifierThread classes and is executed when the backend calculates the settlement.

REQUIREMENT
Install a Java JDK (with javac and java available on PATH). Java 8 or later is recommended.

Rabbit-and-carrot wallpaper is included and displayed on the welcome, input, and results screens. Run using Run_HostelSplit_GUI.bat so the image resource is copied into the output folder.
