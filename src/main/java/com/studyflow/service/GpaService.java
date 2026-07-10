package com.studyflow.service;

import com.studyflow.dto.GpaCourseRequest;
import com.studyflow.entity.GpaCourse;
import com.studyflow.entity.User;
import com.studyflow.repository.GpaCourseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class GpaService {

    private final GpaCourseRepository gpaCourseRepository;

    public GpaService(GpaCourseRepository gpaCourseRepository) {
        this.gpaCourseRepository = gpaCourseRepository;
    }

    @Transactional(readOnly = true)
    public List<GpaCourse> list(User user) {
        return gpaCourseRepository.findByUserOrderByCourseNameAsc(user);
    }

    @Transactional
    public GpaCourse add(GpaCourseRequest request, User user) {
        GpaCourse course = new GpaCourse();
        course.setCourseName(request.getCourseName().trim());
        course.setGrade(request.getGrade().trim().toUpperCase(Locale.ROOT));
        course.setCredit(request.getCredit());
        course.setWeighted(request.isWeighted());
        course.setUser(user);
        return gpaCourseRepository.save(course);
    }

    @Transactional
    public void delete(Long id, User user) {
        gpaCourseRepository.findByIdAndUser(id, user).ifPresent(gpaCourseRepository::delete);
    }

    @Transactional(readOnly = true)
    public double calculateGpa(User user) {
        return calculateGpa(list(user));
    }

    public double calculateGpa(List<GpaCourse> courses) {
        double totalPoints = 0;
        double totalCredits = 0;
        for (GpaCourse course : courses) {
            double points = gradeToPoints(course.getGrade());
            if (course.isWeighted()) {
                points = Math.min(points + 1.0, 5.0);
            }
            totalPoints += points * course.getCredit();
            totalCredits += course.getCredit();
        }
        return totalCredits == 0 ? 0 : Math.round((totalPoints / totalCredits) * 100.0) / 100.0;
    }

    public double gradeToPoints(String grade) {
        if (grade == null) {
            return 0;
        }
        return switch (grade.trim().toUpperCase(Locale.ROOT)) {
            case "A+", "A" -> 4.0;
            case "A-" -> 3.7;
            case "B+" -> 3.3;
            case "B" -> 3.0;
            case "B-" -> 2.7;
            case "C+" -> 2.3;
            case "C" -> 2.0;
            case "C-" -> 1.7;
            case "D+" -> 1.3;
            case "D" -> 1.0;
            default -> 0.0;
        };
    }
}
