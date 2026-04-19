package com.example.resumetailor.service;

import com.example.resumetailor.model.Experience;
import com.example.resumetailor.model.Project;
import com.example.resumetailor.model.Resume;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PageCalibrationService {

    public CalibrationResult calibrate(Resume resume) {
        Resume calibrated = deepCopy(resume);
        int score = contentScore(calibrated);
        List<String> actions = new ArrayList<>();

        if (score > 220) {
            trim(calibrated, actions);
        } else if (score < 120) {
            expand(calibrated, actions);
        } else {
            actions.add("Content length already near one-page target.");
        }
        return new CalibrationResult(calibrated, actions, score);
    }

    private int contentScore(Resume r) {
        int bullets = 0;
        for (Experience e : r.getExperience()) {
            bullets += e.getBullets().size();
        }
        for (Project p : r.getProjects()) {
            bullets += p.getBullets().size();
        }
        int skillWeight = r.getSkills().size() * 2;
        int summaryWeight = (r.getSummary() == null ? 0 : r.getSummary().length() / 25);
        return bullets * 10 + skillWeight + summaryWeight;
    }

    private void trim(Resume r, List<String> actions) {
        for (Experience e : r.getExperience()) {
            if (e.getBullets().size() > 3) {
                e.setBullets(e.getBullets().subList(0, 3));
                actions.add("Trimmed one or more experience bullets for page fit.");
            }
        }
        for (Project p : r.getProjects()) {
            if (p.getBullets().size() > 3) {
                p.setBullets(p.getBullets().subList(0, 3));
                actions.add("Trimmed one or more project bullets for page fit.");
            }
        }
    }

    private void expand(Resume r, List<String> actions) {
        int expanded = 0;
        for (Project p : r.getProjects()) {
            if (expanded >= 3) {
                break;
            }
            if (!p.getBullets().isEmpty()) {
                List<String> updated = new ArrayList<>(p.getBullets());
                String last = updated.get(updated.size() - 1);
                if (!last.toLowerCase().contains("impact")) {
                    updated.set(updated.size() - 1, last + " with measurable impact on reliability and maintainability");
                    p.setBullets(updated);
                    expanded++;
                }
            }
        }
        if (expanded > 0) {
            actions.add("Expanded up to 3 bullets by one short clause to improve page fill.");
        }
    }

    private Resume deepCopy(Resume source) {
        Resume copy = new Resume();
        copy.setName(source.getName());
        copy.setEmail(source.getEmail());
        copy.setPhone(source.getPhone());
        copy.setLocation(source.getLocation());
        copy.setSummary(source.getSummary());
        copy.setSkills(new ArrayList<>(source.getSkills()));
        copy.setEducation(new ArrayList<>(source.getEducation()));

        List<Experience> experiences = new ArrayList<>();
        for (Experience e : source.getExperience()) {
            Experience x = new Experience();
            x.setTitle(e.getTitle());
            x.setCompany(e.getCompany());
            x.setDuration(e.getDuration());
            x.setTechnologies(new ArrayList<>(e.getTechnologies()));
            x.setBullets(new ArrayList<>(e.getBullets()));
            experiences.add(x);
        }
        copy.setExperience(experiences);

        List<Project> projects = new ArrayList<>();
        for (Project p : source.getProjects()) {
            Project x = new Project();
            x.setName(p.getName());
            x.setDescription(p.getDescription());
            x.setTechnologies(new ArrayList<>(p.getTechnologies()));
            x.setBullets(new ArrayList<>(p.getBullets()));
            projects.add(x);
        }
        copy.setProjects(projects);
        return copy;
    }

    public record CalibrationResult(Resume resume, List<String> actions, int contentScore) {
    }
}
