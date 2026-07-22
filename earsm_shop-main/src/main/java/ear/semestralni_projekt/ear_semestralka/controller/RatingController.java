package ear.semestralni_projekt.ear_semestralka.controller;

import ear.semestralni_projekt.ear_semestralka.dto.RatingDto;
import ear.semestralni_projekt.ear_semestralka.dto.mapper.RatingDtoMapper;
import ear.semestralni_projekt.ear_semestralka.model.Rating;
import ear.semestralni_projekt.ear_semestralka.model.User;
import ear.semestralni_projekt.ear_semestralka.security.SecurityUtils;
import ear.semestralni_projekt.ear_semestralka.service.RatingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rest/ratings")
@PreAuthorize("hasRole('CUSTOMER')")
public class RatingController {
    private final RatingService ratingService;
    private final RatingDtoMapper ratingDtoMapper;

    public RatingController(RatingService ratingService, RatingDtoMapper ratingDtoMapper) {
        this.ratingService = ratingService;
        this.ratingDtoMapper = ratingDtoMapper;
    }

    /**
     * Add a new rating or update an existing one for a product
     * POST /rest/ratings
     * Body: { "productId": 5, "stars": 5 }
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    public RatingDto addOrUpdateRating(@RequestBody RatingDto dto) {
        User currentUser = SecurityUtils.getCurrentUser();
        Rating rating = ratingService.addOrUpdateRating(currentUser.getId(), dto.productId(), dto.stars());
        return ratingDtoMapper.toDto(rating);
    }

    /**
     * Get the average star rating for a specific product
     * GET /rest/ratings/average/123
     */
    @GetMapping(value = "/average/{productId}",
            produces = MediaType.APPLICATION_JSON_VALUE)
    public double getAverageStars(@PathVariable Integer productId) {
        return ratingService.getAverageStars(productId);
    }

    /**
     * Delete a user's rating for a specific product
     * DELETE /rest/ratings?productId=5
     */
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteRating(@RequestParam Integer productId) {
        User currentUser = SecurityUtils.getCurrentUser();
        ratingService.deleteRating(currentUser.getId(), productId);
    }
}
