HEALTHFIRST PHARMACY INVENTORY MANAGEMENT SYSTEM (PIMS)
PRO 732 Assignment

Student name:   SIPHESIHLE Tshabalala
Student number: 402411931


WHAT IT IS
A desktop program designed for a pharmacy called "HealthFirst". It give the admin abilities to look after
the medicines, suppliers, cashier accounts and reports. The cashiers are able to sell
medicines at a till screen that prints and saves a bill.

I Built with these languages:
Java, Swing, JDBC and MySQL.

REQUIREMENTS
- Java 8+
- MySQL Server (I used my root account)
- MySQL Connector/J (provided inside SIPHESIHLE_PIMS.exe)


SETTING UP
1. Start MySQL.
2. Import the database. Using Workbench open database.sql and run it, or open in a
   terminal type:  mysql -u root -p < database.sql
   This drops and recreates healthfirst_pims, so it also resets the data. 
3. The connection settings are at the top of DB.java (host, port, database,
   username, password). Change the password to your root account,
   then compile again.
4. Double-click SIPHESIHLE_PIMS.exe.

To compile and run from the source folder (Windows):
   javac -cp mysql-connector-j-26_7_0.jar -d out src\*.java
   java -cp "out;mysql-connector-j-26_7_0.jar" App


LOGIN DETAILS (Default)
   Admin:    admin / admin123
   Cashier:  cashier / cash123

Two accounts are in the database (Employees)
   Admin:    SHYBOY / shy123
   Cashier:  BONGS / BONG123

Passwords are saved using SHA-256 hashes, not plain text.


ADMIN SCREEN
The login sends admins to admin Dashboard. There are five tabs.

Dashboard
  Four boxes: total medicines, low stock items, medicines expiring within a
  month, and today's sales. Refresh updates them.

Manage Medicines
  Fill in the form and press Add. Click a row in the table to load it into
  the form, change what you need and press Update. Delete asks first. Clear
  empties the form. Pick the supplier from the drop-down list. The expiry
  date is typed as "yyyy-MM-dd", e.g. "2027-03-31".

Manage Suppliers
  Manage supplier information: name, contact person, phone, email and address.

Manage Users
  Create cashier accounts here. When editing a user, leave the password empty 
  to keep the old one.

Reports
  Four tabs:
  - Sales= Shows every sale with its date, cashier and total. Type a From and To
    date to filter. The line at the bottom gives the number of sales and the
    total amount.
  - Item-Wise= Shows quantity sold and revenue for each medicine, best sellers
    first. Similar date filter.
  - Low Stock= Displays medicines where stock is low or below the reorder level, with
    their supplier.
  - Expiry= Displays medicines expiring in the next month, and below that the ones
    that have already expired.


CASHIER SCREEN:
The cashier only sees the Point-Of-Sale (POS) screen.  No admin controls!!

1. -Type part of a name, company or medicine type in the search box and press
   Search. 
   -Show All brings back the full list. 
   -The table shows price, stock and expiry date, and selecting a row shows the details under the table.
2. Select a medicine, set the quantity and press Add to Cart. Double-clicking
   a medicine also adds one. Adding the same medicine again adds to the
   quantity already in the cart.
3. In the cart on the right you can use Remove, Change Quantity or Clear
   Cart. The total is at the bottom.
4. Press Checkout and confirm. The sale is saved, the stock goes down, and
   the bill window opens.
5. On the bill window, Print opens the normal print options, Save writes a
   .txt file of the bill, and Close goes back to the till.
6. Logout is at the top right.

FEATURES I ADDED:
A medicine that has expired cannot be added to the cart.
You cannot add more than what is in stock.
Checkout is one database transaction. If anything fails, nothing is saved.
An admin cannot delete their own account or change their own role.
A medicine, supplier or user that is already linked to sales cannot be 
deleted, due to the foreign keys.
The sample expiry dates are set from the day the script is imported, so 
the expiry and low stock reports have data straight away.



NB: The exe needs Java installed and does not include MySQL.