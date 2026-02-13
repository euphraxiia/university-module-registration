package za.ac.university.registration.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import za.ac.university.registration.model.Module;
import za.ac.university.registration.model.enums.ModuleLevel;
import za.ac.university.registration.repository.ModuleRepository;

import java.util.List;

/**
 * REST controller for module queries
 */
@RestController
@RequestMapping("/api/v1/modules")
@CrossOrigin(origins = "*")
@Tag(name = "Modules", description = "Module information and search")
public class ModuleController {

    private final ModuleRepository moduleRepository;

    @Autowired
    public ModuleController(ModuleRepository moduleRepository) {
        this.moduleRepository = moduleRepository;
    }

    @GetMapping
    @Operation(summary = "Get all modules")
    public ResponseEntity<List<Module>> getAllModules() {
        return ResponseEntity.ok(moduleRepository.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get module by ID")
    public ResponseEntity<Module> getModuleById(@PathVariable Long id) {
        return moduleRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/code/{code}")
    @Operation(summary = "Get module by code")
    public ResponseEntity<Module> getModuleByCode(@PathVariable String code) {
        return moduleRepository.findByModuleCode(code)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/level/{level}")
    @Operation(summary = "Get modules by level")
    public ResponseEntity<List<Module>> getModulesByLevel(@PathVariable ModuleLevel level) {
        return ResponseEntity.ok(moduleRepository.findByLevel(level));
    }

    @GetMapping("/search")
    @Operation(summary = "Search modules by keyword")
    public ResponseEntity<List<Module>> searchModules(@RequestParam String keyword) {
        return ResponseEntity.ok(moduleRepository.searchModules(keyword));
    }

    @GetMapping("/available")
    @Operation(summary = "Get available modules for a semester")
    public ResponseEntity<List<Module>> getAvailableModules(
            @RequestParam Integer semester,
            @RequestParam Integer year) {
        return ResponseEntity.ok(moduleRepository.findAvailableModules(semester, year));
    }
}
