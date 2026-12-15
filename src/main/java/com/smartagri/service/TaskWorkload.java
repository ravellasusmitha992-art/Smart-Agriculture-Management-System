package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class TaskWorkload {
    public record Entry(String owner,String priority,String status,String dueDate) {}
    public record Row(String owner,int open,int overdue,int highPriority,int undated) {}
    public record Result(LocalDate asOf,List<Row> assignees,int completed) {}
    public static Result calculate(LocalDate asOf,List<Entry> entries){
        Map<String,int[]> counts=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);int completed=0;
        for(var e:entries){if("Completed".equals(e.status())){completed++;continue;}String owner=e.owner()==null||e.owner().isBlank()?"Unassigned":e.owner().strip();var a=counts.computeIfAbsent(owner,k->new int[4]);a[0]++;var due=FarmCalendar.parseDate(e.dueDate());if(due.isEmpty())a[3]++;else if(due.get().isBefore(asOf))a[1]++;if("High".equals(e.priority()))a[2]++;}
        List<Row> rows=new ArrayList<>();counts.forEach((owner,a)->rows.add(new Row(owner,a[0],a[1],a[2],a[3])));rows.sort(Comparator.comparingInt(Row::overdue).reversed().thenComparing(Row::owner));return new Result(asOf,List.copyOf(rows),completed);
    }
}
