package com.example.parkwise.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.annotation.Nullable;

public class DatabaseHelper extends SQLiteOpenHelper {

    // --- Database Info ---
    private static final String DATABASE_NAME = "parkwise.db";
    // 1. MODIFIED: Increment the database version. This will trigger onUpgrade().
    private static final int DATABASE_VERSION = 2;

    // ... (All other constants are the same)
    private static DatabaseHelper instance;
    public static final String TABLE_USERS = "users";
    public static final String TABLE_PARKING_SLOTS = "parking_slots";
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_USER_NAME = "username";
    public static final String COLUMN_USER_EMAIL = "email";
    public static final String COLUMN_USER_PASSWORD = "password";
    public static final String COLUMN_SLOT_NAME = "name";
    public static final String COLUMN_SLOT_LOCATION = "location";
    public static final String COLUMN_SLOT_PRICE = "price_per_hour";
    public static final String COLUMN_SLOT_IS_FAVORITE = "is_favorite";
    public static final String COLUMN_BOOKING_USER_ID = "user_id";
    public static final String COLUMN_BOOKING_SLOT_ID = "slot_id";
    public static final String COLUMN_BOOKING_DATE = "booking_date";
    public static final String COLUMN_BOOKING_START_TIME = "start_time";
    public static final String COLUMN_BOOKING_END_TIME = "end_time";
    public static final String COLUMN_BOOKING_TOTAL_COST = "total_cost";

    // 2. MODIFIED: The CREATE statement for the bookings table now includes the end_time.
    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE " + TABLE_BOOKINGS + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_BOOKING_USER_ID + " INTEGER NOT NULL,"
            + COLUMN_BOOKING_SLOT_ID + " INTEGER NOT NULL,"
            + COLUMN_BOOKING_DATE + " TEXT NOT NULL,"
            + COLUMN_BOOKING_START_TIME + " TEXT NOT NULL,"
            + COLUMN_BOOKING_END_TIME + " TEXT NOT NULL," // This was "N/A" before
            + COLUMN_BOOKING_TOTAL_COST + " REAL NOT NULL,"
            + "FOREIGN KEY(" + COLUMN_BOOKING_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_ID + "),"
            + "FOREIGN KEY(" + COLUMN_BOOKING_SLOT_ID + ") REFERENCES " + TABLE_PARKING_SLOTS + "(" + COLUMN_ID + ")"
            + ")";
    // ... (CREATE_TABLE_USERS and CREATE_TABLE_PARKING_SLOTS are unchanged)
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + COLUMN_USER_NAME + " TEXT NOT NULL UNIQUE," + COLUMN_USER_EMAIL + " TEXT NOT NULL UNIQUE," + COLUMN_USER_PASSWORD + " TEXT NOT NULL" + ")";
    private static final String CREATE_TABLE_PARKING_SLOTS = "CREATE TABLE " + TABLE_PARKING_SLOTS + "(" + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," + COLUMN_SLOT_NAME + " TEXT NOT NULL," + COLUMN_SLOT_LOCATION + " TEXT NOT NULL," + COLUMN_SLOT_PRICE + " REAL NOT NULL," + COLUMN_SLOT_IS_FAVORITE + " INTEGER NOT NULL DEFAULT 0" + ")";


    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // No changes here
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_PARKING_SLOTS);
        db.execSQL(CREATE_TABLE_BOOKINGS);
        populateInitialParkingSlots(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // This method is called when DATABASE_VERSION is increased.
        // For this project, our simple strategy is to delete everything and recreate.
        // In a real production app, you would write migration scripts here (e.g., ALTER TABLE).
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PARKING_SLOTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    private void populateInitialParkingSlots(SQLiteDatabase db) {
        // First slot
        ContentValues values = new ContentValues();
        values.put(COLUMN_SLOT_NAME, "Pinnamaneni Polyclinic Road Parking");
        values.put(COLUMN_SLOT_LOCATION, "Near Benz Circle, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 55);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Second slot
        values.put(COLUMN_SLOT_NAME, "PVP Square Mall - Basement B2");
        values.put(COLUMN_SLOT_LOCATION, "MG Road, Labbipet, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 75);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Third slot
        values.put(COLUMN_SLOT_NAME, "Besant Road Commercial Complex");
        values.put(COLUMN_SLOT_LOCATION, "Besant Road, Governorpet, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 30);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Fourth slot
        values.put(COLUMN_SLOT_NAME, "Railway Station - Zone C");
        values.put(COLUMN_SLOT_LOCATION, "Vijayawada Junction Railway Station");
        values.put(COLUMN_SLOT_PRICE, 25);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // New Data (Additional parking slots)

        // Fifth slot
        values.put(COLUMN_SLOT_NAME, "Sri Nagar Park - Parking Area");
        values.put(COLUMN_SLOT_LOCATION, "NTR Circle, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 35);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Sixth slot
        values.put(COLUMN_SLOT_NAME, "Ravindra Bharathi Auditorium Parking");
        values.put(COLUMN_SLOT_LOCATION, "M.G. Road, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 40);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Seventh slot
        values.put(COLUMN_SLOT_NAME, "Rajiv Gandhi International Airport Parking");
        values.put(COLUMN_SLOT_LOCATION, "Gannavaram, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 65);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Eighth slot
        values.put(COLUMN_SLOT_NAME, "Pandit Nehru Bus Station Parking");
        values.put(COLUMN_SLOT_LOCATION, "Moghalrajpuram, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 20);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Ninth slot
        values.put(COLUMN_SLOT_NAME, "Central Mall Parking");
        values.put(COLUMN_SLOT_LOCATION, "Sivalayam Street, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 42);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Tenth slot
        values.put(COLUMN_SLOT_NAME, "Kailasagiri Viewpoint Parking");
        values.put(COLUMN_SLOT_LOCATION, "Kailasagiri Hills, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 57);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Eleventh slot
        values.put(COLUMN_SLOT_NAME, "Vijayawada Bus Depot Parking");
        values.put(COLUMN_SLOT_LOCATION, "Bus Station Road, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 300);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Twelfth slot
        values.put(COLUMN_SLOT_NAME, "Tirupati Highway Parking Area");
        values.put(COLUMN_SLOT_LOCATION, "NH16, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 20);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();

        // Thirteenth slot
        values.put(COLUMN_SLOT_NAME, "MG Road Parking Lot");
        values.put(COLUMN_SLOT_LOCATION, "MG Road, Labbipet, Vijayawada");
        values.put(COLUMN_SLOT_PRICE, 43);
        db.insert(TABLE_PARKING_SLOTS, null, values);
        values.clear();
    }


    // 3. MODIFIED: The addBooking method now accepts an endTime.
    public long addBooking(long userId, long slotId, String date, String startTime, String endTime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COLUMN_BOOKING_USER_ID, userId);
        values.put(COLUMN_BOOKING_SLOT_ID, slotId);
        values.put(COLUMN_BOOKING_DATE, date);
        values.put(COLUMN_BOOKING_START_TIME, startTime);
        values.put(COLUMN_BOOKING_END_TIME, endTime); // <-- NEW
        values.put(COLUMN_BOOKING_TOTAL_COST, 0.0); // We'll calculate this in the activity later

        return db.insert(TABLE_BOOKINGS, null, values);
    }

    // --- (All other methods like addUser, checkUser, etc., are unchanged) ---
    public long addUser(String username, String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_NAME, username);
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);
        return db.insert(TABLE_USERS, null, values);
    }
    public long checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_ID};
        String selection = COLUMN_USER_NAME + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};
        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
        long userId = -1;
        if (cursor.moveToFirst()) {
            int idIndex = cursor.getColumnIndex(COLUMN_ID);
            if (idIndex != -1) {
                userId = cursor.getLong(idIndex);
            }
        }
        cursor.close();
        return userId;
    }
    public Cursor getUserDetails(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_NAME, COLUMN_USER_EMAIL};
        String selection = COLUMN_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        return db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);
    }
    // Add this method inside DatabaseHelper.java

    /**
     * Retrieves all bookings for a specific user, joining with the parking_slots table
     * to get the slot name and location.
     * @param userId The ID of the user whose bookings to fetch.
     * @return A Cursor containing the combined booking and slot details.
     */
    public Cursor getBookingsForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();

        // This is a raw SQL query with a JOIN
        String query = "SELECT " +
                "b." + COLUMN_ID + " AS booking_id, " +
                "b." + COLUMN_BOOKING_DATE + ", " +
                "b." + COLUMN_BOOKING_START_TIME + ", " +
                "b." + COLUMN_BOOKING_END_TIME + ", " +
                "p." + COLUMN_SLOT_NAME + ", " +
                "p." + COLUMN_SLOT_LOCATION + " " +
                "FROM " + TABLE_BOOKINGS + " b " +
                "INNER JOIN " + TABLE_PARKING_SLOTS + " p ON b." + COLUMN_BOOKING_SLOT_ID + " = p." + COLUMN_ID + " " +
                "WHERE b." + COLUMN_BOOKING_USER_ID + " = ? " +
                "ORDER BY b." + COLUMN_BOOKING_DATE + " DESC, b." + COLUMN_BOOKING_START_TIME + " DESC";

        // The selection arguments for the WHERE clause
        String[] selectionArgs = {String.valueOf(userId)};

        return db.rawQuery(query, selectionArgs);
    }
    // Add this method inside DatabaseHelper.java

    /**
     * Gets the price per hour for a specific parking slot.
     * @param slotId The ID of the slot.
     * @return The price per hour, or 0.0 if not found.
     */
    public double getPriceForSlot(long slotId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PARKING_SLOTS,
                new String[]{COLUMN_SLOT_PRICE},
                COLUMN_ID + " = ?",
                new String[]{String.valueOf(slotId)},
                null, null, null);

        double price = 0.0;
        if (cursor != null && cursor.moveToFirst()) {
            int priceIndex = cursor.getColumnIndex(COLUMN_SLOT_PRICE);
            if (priceIndex != -1) {
                price = cursor.getDouble(priceIndex);
            }
            cursor.close();
        }
        return price;
    }
    public Cursor getAllParkingSlots() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.query(TABLE_PARKING_SLOTS, null, null, null, null, null, null);
    }
}