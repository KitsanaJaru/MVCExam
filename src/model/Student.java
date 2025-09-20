package model;

public class Student {
    public String studentId, prefix, firstName, lastName, birthdate, currentSchool, email;
    public String fullName(){ return (prefix==null?"":prefix)+" "+(firstName==null?"":firstName)+" "+(lastName==null?"":lastName); }
}