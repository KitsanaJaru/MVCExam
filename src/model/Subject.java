package model;

public class Subject {
    public String subjectId, name, teacher, prereqId;
    public int credits, maxCapacity, currentEnrolled;
    public boolean isFull(){ return maxCapacity != -1 && currentEnrolled >= maxCapacity; }
}