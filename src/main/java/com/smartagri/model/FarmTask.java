package com.smartagri.model;
import jakarta.persistence.*;
@Entity
public class FarmTask {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 private String title, assignedTo, dueDate, priority, status;
 public FarmTask() {}
 public FarmTask(String title,String assignedTo,String dueDate,String priority,String status){this.title=title;this.assignedTo=assignedTo;this.dueDate=dueDate;this.priority=priority;this.status=status;}
 public Long getId(){return id;} public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getAssignedTo(){return assignedTo;} public void setAssignedTo(String v){assignedTo=v;}
 public String getDueDate(){return dueDate;} public void setDueDate(String v){dueDate=v;}
 public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
