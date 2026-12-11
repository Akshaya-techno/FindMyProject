/*
 * You can use the following import statements
 *
 * import java.util.ArrayList;
 * import java.util.List;
 * 
 */

// Write your code here
package com.example.findmyproject.repository;

import com.example.findmyproject.model.*;
import java.util.List;

public interface ResearcherRepository {
    List<Researcher> getResearchers();

    Researcher addResearcher(Researcher researcher);

    Researcher getResearcherById(int researcherId);

    Researcher updateResearcher(int researcherId, Researcher researcher);

    void deleteResearcher(int researcherId);

    List<Project> getResearcherProjects(int researcherId);

}
