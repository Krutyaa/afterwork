package ru.afterwork;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Controller
public class AdventureController {
    private final AdventureRepository repository;
    private final SeedData seedData;

    AdventureController(AdventureRepository repository, SeedData seedData) {
        this.repository = repository;
        this.seedData = seedData;
    }

    @GetMapping("/")
    public String home(@RequestParam(defaultValue = "Все") String category, Model model) {
        seedData.ensureStarterIdeas();
        List<Adventure> all = repository.findAll();
        List<String> categories = all.stream().map(Adventure::getCategory).distinct().sorted().toList();
        List<Adventure> visible = all.stream()
                .filter(a -> category.equals("Все") || a.getCategory().equals(category))
                .toList();
        model.addAttribute("adventures", visible);
        model.addAttribute("categories", categories);
        model.addAttribute("category", category);
        model.addAttribute("total", all.size());
        model.addAttribute("done", all.stream().filter(Adventure::isCompleted).count());
        model.addAttribute("currentTime", LocalTime.now(ZoneId.of("Europe/Moscow")).format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        return "index";
    }

    private Adventure chooseRandomIdea() {
        seedData.ensureStarterIdeas();
        List<Adventure> ideas = repository.findByCompletedFalseOrderByIdAsc();
        return ideas.isEmpty() ? null : ideas.get(ThreadLocalRandom.current().nextInt(ideas.size()));
    }

    @PostMapping("/pick")
    public String pickPageFallback(org.springframework.web.servlet.mvc.support.RedirectAttributes flash) {
        Adventure idea = chooseRandomIdea();
        if (idea == null) {
            flash.addFlashAttribute("pickedMessage", "Все идеи уже прожиты. Добавь новую!");
        } else {
            flash.addFlashAttribute("picked", idea);
        }
        return "redirect:/#picked";
    }

    @PostMapping("/api/pick")
    @ResponseBody
    public PickResponse pickWithoutReload() {
        Adventure idea = chooseRandomIdea();
        if (idea == null) return new PickResponse(false, "", "", "", 0, "Все идеи уже прожиты. Добавь новую!");
        return new PickResponse(true, idea.getTitle(), idea.getDescription(), idea.getCategory(), idea.getMinutes(), "");
    }

    public record PickResponse(boolean success, String title, String description, String category, int minutes, String message) {}

    @PostMapping("/adventures")
    public String add(@RequestParam String title, @RequestParam String description, @RequestParam String category,
                      @RequestParam(defaultValue = "30") int minutes) {
        if (!title.isBlank() && !description.isBlank() && !category.isBlank()) {
            repository.save(new Adventure(title.trim(), description.trim(), category.trim(), Math.max(5, Math.min(minutes, 240))));
        }
        return "redirect:/";
    }

    @PostMapping("/adventures/{id}/done")
    public String done(@PathVariable Long id) {
        repository.findById(id).ifPresent(a -> { a.setCompleted(!a.isCompleted()); repository.save(a); });
        return "redirect:/";
    }
}
