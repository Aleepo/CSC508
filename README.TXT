CAMPUS FOOD ORDERING | CSC508 sample
Extract the folder. In BlueJ choose Project > Open Project and select CampusFood.
Compile, right-click GUIMain, run main and accept {}. If needed use Open Non BlueJ
Project on the extracted source folder. No external libraries required.

Problem: During lunch, cashiers can lose track of handwritten tickets and cancellations.
The app gives cashiers a serving sequence and helps stall owners check demand.

Try this on a fresh copy:
1. Search for Teh Ais. Place 2 for Ali. Return to Menu and order 1 Nasi Lemak
   for Mei, then 3 Mee Goreng for Ravi.
2. Cancel Mei, then Ravi. Close and reopen. Undo twice. The pending order
   should now be Ali, Ravi, Mei. Undo sends a ticket to the rear.
3. Serve next twice. Popularity shows Mee Goreng 3, Teh Ais 2, Nasi Lemak 0.
   Total served sales should be RM 17.50. Mei is still pending.
4. Select a menu item and change its price. Existing tickets keep their original
   price. Deleting removes the item from ranking but preserves past sales.

Design notes
GUIMain owns all Swing views. One ticket covers one item and its quantity.
MenuList uses a singly linked list. Exact name search ignores case, O(n).
OrderQueue uses front and rear pointers for O(1) enqueue and dequeue.
Cancelling by ticket scans the queue, O(n). CancelStack push and pop are O(1).
PopularitySort counts served units by ID then insertion-sorts a copy. The sort
is O(m squared) worst case for m items. Counting scans up to m items per ticket.
FoodStore writes tab-separated UTF-8 campus-food.txt in the working directory.
Hover over the status line to see the path. Use one running instance at a time.
Missing or empty files start with sample items. Back up your file before testing.
Extras: bill calculation, undo cancellation, and sales summary.
