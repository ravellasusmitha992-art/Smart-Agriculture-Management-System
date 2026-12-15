package com.smartagri.service;
import java.util.*;
import java.time.*;
import java.math.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TaskWorkloadTest {
 @Test void excludesCompletedAndDistinguishesDueToday(){var r=TaskWorkload.calculate(LocalDate.of(2025,1,2),List.of(new TaskWorkload.Entry("A","High","Pending","2025-01-01"),new TaskWorkload.Entry("a","Low","Pending","2025-01-02"),new TaskWorkload.Entry("A","Low","Completed","2025-01-01"),new TaskWorkload.Entry(null,"High","Pending","bad")));assertEquals(1,r.completed());assertEquals(1,r.assignees().get(0).overdue());assertEquals(2,r.assignees().get(0).open());assertEquals(1,r.assignees().get(1).undated());}
}
