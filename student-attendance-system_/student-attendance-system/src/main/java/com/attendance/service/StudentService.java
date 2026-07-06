package com.attendance.service;

import com.attendance.entity.Student;
import com.attendance.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    @Value("${app.upload.dir}")
    private String uploadDir;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }
    

    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id " + id));
    }

    public Student saveStudent(Student student, MultipartFile photo) throws IOException {
        if (photo != null && !photo.isEmpty()) {
            student.setPhotoPath(storePhoto(photo));
        }
        return studentRepository.save(student);
    }

    public Student updateStudent(Long id, Student updated, MultipartFile photo) throws IOException {
        Student existing = getStudentById(id);
        existing.setName(updated.getName());
        existing.setRollNumber(updated.getRollNumber());
        existing.setClassName(updated.getClassName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());

        // Only replace the photo if a new file was actually uploaded
        if (photo != null && !photo.isEmpty()) {
            existing.setPhotoPath(storePhoto(photo));
        }
        return studentRepository.save(existing);
    }

    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    /**
     * Saves the uploaded photo to disk under app.upload.dir with a unique
     * file name (to avoid collisions) and returns that file name to be
     * stored in the students.photo_path column.
     */
    private String storePhoto(MultipartFile photo) throws IOException {
        Path uploadPath = Paths.get(uploadDir);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalName = sanitizeFileName(photo.getOriginalFilename());
        String fileName = UUID.randomUUID() + "_" + originalName;
        Path target = uploadPath.resolve(fileName);

        try (InputStream in = photo.getInputStream()) {
            Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
        }
        return fileName;
    }

    private String sanitizeFileName(String name) {
        if (name == null || name.isBlank()) {
            return "photo.jpg";
        }
        return name.replaceAll("\\s+", "_");
    }
}
