package com.example.escapeminesserver;

import android.os.Parcel;
import android.os.Parcelable;

public class GameState implements Parcelable {
    public String userName;
    public String userEmail;
    public long startTime;
    public long endTime;
    public String date;
    public int playerX;
    public int playerY;
    public int speed;

    public GameState() {
    }

    public GameState(String userName, String userEmail, long startTime, long endTime,
                     String date, int playerX, int playerY, int speed) {
        this.userName = userName;
        this.userEmail = userEmail;
        this.startTime = startTime;
        this.endTime = endTime;
        this.date = date;
        this.playerX = playerX;
        this.playerY = playerY;
        this.speed = speed;
    }

    public GameState(Parcel in) {
        userName = in.readString();
        userEmail = in.readString();
        startTime = in.readLong();
        endTime = in.readLong();
        date = in.readString();
        playerX = in.readInt();
        playerY = in.readInt();
        speed = in.readInt();
    }

    public static final Creator<GameState> CREATOR = new Creator<GameState>() {
        @Override
        public GameState createFromParcel(Parcel in) {
            return new GameState(in);
        }

        @Override
        public GameState[] newArray(int size) {
            return new GameState[size];
        }
    };

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(userName);
        dest.writeString(userEmail);
        dest.writeLong(startTime);
        dest.writeLong(endTime);
        dest.writeString(date);
        dest.writeInt(playerX);
        dest.writeInt(playerY);
        dest.writeInt(speed);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // Getters and Setters

    public String getUserName() {
        return userName;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getEndTime() {
        return endTime;
    }

    public String getDate() {
        return date;
    }

    public int getPlayerX() {
        return playerX;
    }

    public int getPlayerY() {
        return playerY;
    }

    public int getSpeed() {
        return speed;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setPlayerX(int playerX) {
        this.playerX = playerX;
    }

    public void setPlayerY(int playerY) {
        this.playerY = playerY;
    }

    public void setSpeed(int speed) {
        this.speed = speed;
    }
}
