/*
 * You can use the following import statements
 *
 * import org.springframework.beans.factory.annotation.Autowired;
 * import org.springframework.http.HttpStatus;
 * import org.springframework.stereotype.Service;
 * import org.springframework.web.server.ResponseStatusException;
 * 
 * import java.util.*;
 *
 */

// Write your code here
package com.example.findmyproject.service;

import com.example.findmyproject.model.*;
import com.example.findmyproject.repository.ProjectJpaRepository;
import com.example.findmyproject.repository.ResearcherJpaRepository;
import com.example.findmyproject.repository.ResearcherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;

@Service
public class ResearcherJpaService implements ResearcherRepository {

    @Autowired
    private ResearcherJpaRepository researcherJpaRepository;

    @Autowired
    private ProjectJpaRepository projectJpaRepository;

    @Override

    public List<Researcher> getResearchers() {
        return researcherJpaRepository.findAll();
    }

    @Override
    public Researcher getResearcherById(int researcherId) {
        try {
            return researcherJpaRepository.findById(researcherId).get();
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    @Override
    public Researcher addResearcher(Researcher researcher) {

        List<Integer> projectIds = new ArrayList<>();
        if (researcher.getProjects() != null) {
            for (Project project : researcher.getProjects()) {
                projectIds.add(project.getProjectId());
            }
        }
        List<Project> projects = projectJpaRepository.findAllById(projectIds);
        if (projects.size() != projectIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        researcher.setProjects(projects);
        return researcherJpaRepository.save(researcher);
    }

    public Researcher updateResearcher(int researcherId, Researcher researcher) {
        try {
            Researcher existingResearcher = researcherJpaRepository.findById(researcherId).get();
            if (researcher.getResearcherName() != null) {
                existingResearcher.setResearcherName(researcher.getResearcherName());
            }
            if (researcher.getSpecialization() != null) {
                existingResearcher.setSpecialization(researcher.getSpecialization());
            }

            if (researcher.getProjects() != null) {
                List<Integer> projectIds = new ArrayList<>();
                for (Project project : researcher.getProjects()) {
                    projectIds.add(project.getProjectId());
                }

                List<Project> projects = projectJpaRepository.findAllById(projectIds);
                if (projects.size() != projectIds.size()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
                }

                existingResearcher.setProjects(projects);
            }

            return researcherJpaRepository.save(existingResearcher);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
    }

    public void deleteResearcher(int researcherId) {
        try {
            researcherJpaRepository.findById(researcherId).get();
            researcherJpaRepository.deleteById(researcherId);
        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        throw new ResponseStatusException(HttpStatus.NO_CONTENT);
    }

    public List<Project> getResearcherProjects(int researcherId) {
        try {
            Researcher researcher = researcherJpaRepository.findById(researcherId).get();
            return researcher.getProjects();

        } catch (NoSuchElementException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

    }

}