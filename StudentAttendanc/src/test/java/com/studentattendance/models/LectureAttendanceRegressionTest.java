package com.studentattendance.models;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LectureAttendanceRegressionTest {
    @Test
    void removesOnlyTheSelectedStudentWhenNamesMatch() {
        Course course = new Course();
        Student first = new Student("Demo Student", "", "", "0001");
        Student second = new Student("Demo Student", "", "", "0002");
        course.addStudent(first);
        course.addStudent(second);
        Lecture lecture = new Lecture("Sample lecture", "", course);
        lecture.setLectureAttendanceById("0001");
        lecture.setLectureAttendanceById("0002");

        lecture.removeLectureAttendance(second);

        assertEquals(1, lecture.getLectureAttendance().size());
        assertSame(first, lecture.getLectureAttendance().get(0));
        assertNotEquals(first, second);
        Student copy = new Student("Different spelling", "", "", "0001");
        assertEquals(first, copy);
        assertEquals(first.hashCode(), copy.hashCode());
    }

    @Test
    void importsFormattedNumericAndTextIdsWithoutDuplicates() throws Exception {
        Course course = new Course();
        Student padded = new Student("Sample A", "", "", "0042");
        Student text = new Student("Sample B", "", "", "0012");
        course.addStudent(padded);
        course.addStudent(text);
        Lecture lecture = new Lecture("Sample lecture", "", course);

        try (HSSFWorkbook workbook = new HSSFWorkbook()) {
            var sheet = workbook.createSheet("Synthetic attendance");
            sheet.createRow(0).createCell(0).setCellValue("Student ID");
            var number = sheet.createRow(1).createCell(0);
            number.setCellValue(42);
            var style = workbook.createCellStyle();
            style.setDataFormat(workbook.createDataFormat().getFormat("0000"));
            number.setCellStyle(style);
            sheet.createRow(2).createCell(0).setCellValue(" 0012 ");
            sheet.createRow(3).createCell(0).setCellValue("0042");

            lecture.setLectureExcelAttendance(workbook);
        }

        assertEquals(2, lecture.getLectureAttendance().size());
        assertSame(padded, lecture.getLectureAttendance().get(0));
        assertSame(text, lecture.getLectureAttendance().get(1));
    }
}
