package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
public final class CropPipeline {
    public record Entry(String season,String status,String sowingDate) {}
    public record Row(String season,int planned,int growing,int harvested,int other,int missingDate) {}
    public record Result(List<Row> seasons,int total) {}
    public static Result calculate(List<Entry> entries){
        Map<String,int[]> groups=new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        for(var e:entries){String season=e.season()==null||e.season().isBlank()?"Unspecified":e.season().strip();var a=groups.computeIfAbsent(season,k->new int[5]);String status=Objects.toString(e.status(),"");switch(status){case "Planned"->a[0]++;case "Growing"->a[1]++;case "Harvested"->a[2]++;default->a[3]++;}if(FarmCalendar.parseDate(e.sowingDate()).isEmpty())a[4]++;}
        List<Row> rows=new ArrayList<>();groups.forEach((season,a)->rows.add(new Row(season,a[0],a[1],a[2],a[3],a[4])));return new Result(List.copyOf(rows),entries.size());
    }
}
