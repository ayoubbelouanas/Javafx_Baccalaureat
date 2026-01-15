package com.pfm.baccalaureat.model.services;

import com.pfm.baccalaureat.model.entities.Category;

import java.util.Map;

public class ScoreService {

    private static final int POINTS_VALID = 10;
    private static final int BONUS_VERIFIED = 5;

    private final ValidationService validationService = new ValidationService();

    public ScoreResult compute(Map<Category, String> inputs, String letter) {

        ScoreResult result = new ScoreResult();

        for (Map.Entry<Category, String> entry : inputs.entrySet()) {
            Category category = entry.getKey();
            String word = entry.getValue();

            if (word == null || word.isBlank()) {
                result.add(category, 0);
                continue;
            }

            ValidationOutcome out;
            try {
                out = validationService.validate(word, letter, category);
            } catch (RuntimeException e) {
                // API HS -> on garde la règle de base: si lettre OK, validé pour catégories libres
                result.add(category, 0);
                continue;
            }

            int points = 0;
            if (out.isValid()) {
                points = POINTS_VALID;
                if (out.isVerifiedByApi()) {
                    points += BONUS_VERIFIED;
                }
            }
            result.add(category, points);
        }

        return result;
    }
}
