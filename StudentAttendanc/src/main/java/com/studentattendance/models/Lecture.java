package com.studentattendance.models;

import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Locale;


public class Lecture implements Serializable{
    private static final long serialVersionUID = 3841994984695127389L;

    private String name;
    private String address;
    private Course course;
    private ArrayList<Student> lectureAttendance = new ArrayList<>();

    public Lecture() {
    }

    public Lecture(String name, String address, Course course) {
        this.name = name;
        this.address = address;
        this.course = course;
    }

    public Lecture(String name, String address, Course course, ArrayList<Student> lectureAttendance) {
        this.name = name;
        this.address = address;
        this.course = course;
        this.lectureAttendance = lectureAttendance;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public ArrayList<Student> getLectureAttendance() {
        return lectureAttendance;
    }
    public void removeLectureAttendance(Student student) {
        lectureAttendance.remove(student);
    }
    public Student getLectureAttendanceById(String id) {
        if (id == null || id.isBlank()) return null;
        for (Student student : lectureAttendance) {
            if (id.equals(student.getId())) return student;
        }
        return null;
    }

    public void setLectureAttendanceById(String id) {
        if (id == null || id.isBlank() || getLectureAttendanceById(id) != null) return;
        for (Student student : getCourse().getStudents()) {
            if (id.equals(student.getId())) {
                lectureAttendance.add(student);
                return;
            }
        }
    }

    public void setLectureExcelAttendance(HSSFWorkbook attendanceFile) {
        if (attendanceFile.getNumberOfSheets() == 0) return;
        DataFormatter formatter = new DataFormatter(Locale.ROOT);
        HSSFSheet sheet = attendanceFile.getSheetAt(0);
        for (Row row : sheet) {
            Cell cell = row.getCell(0);
            if (cell == null) continue;
            CellType type = cell.getCellType();
            if (type != CellType.STRING && type != CellType.NUMERIC) continue;
            setLectureAttendanceById(formatter.formatCellValue(cell).strip());
        }
    }
    public void exportAttendance(String path) throws IOException {
        Path outputFile = Paths.get(path).resolve(safeFileName(getName()) + "-attendance.xls");
        Files.createDirectories(outputFile.getParent());

        try (HSSFWorkbook workbook = new HSSFWorkbook();
             FileOutputStream output = new FileOutputStream(outputFile.toFile())) {
            HSSFSheet sheet = workbook.createSheet("Attendance");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Student ID");
            header.createCell(1).setCellValue("Student Name");
            header.createCell(2).setCellValue("Attendance");

            ArrayList<Student> students = getCourse().getStudents();
            for (int index = 0; index < students.size(); index++) {
                Student student = students.get(index);
                Row row = sheet.createRow(index + 1);
                row.createCell(0).setCellValue(student.getId());
                row.createCell(1).setCellValue(student.getName());
                row.createCell(2).setCellValue(getLectureAttendanceById(student.getId()) != null ? "Present" : "Absent");
            }

            int summaryRow = students.size() + 2;
            Row attendanceSummary = sheet.createRow(summaryRow);
            attendanceSummary.createCell(0).setCellValue("Attendance ratio");
            double ratio = students.isEmpty() ? 0 : (getLectureAttendance().size() * 100.0) / students.size();
            attendanceSummary.createCell(1).setCellValue(String.format("%.1f%%", ratio));
            Row countSummary = sheet.createRow(summaryRow + 1);
            countSummary.createCell(0).setCellValue("Number present");
            countSummary.createCell(1).setCellValue(getLectureAttendance().size());

            for (int column = 0; column < 3; column++) {
                sheet.autoSizeColumn(column);
            }
            workbook.write(output);
        }
    }

    private String safeFileName(String value) {
        return value == null || value.isBlank()
                ? "lecture"
                : value.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    @Override
    public String toString() {
        return "Lecture{" +
                "name='" + name + '\'' +
                ", address='" + address + '\'' +
                ", course=" + course +
                '}';
    }
}
