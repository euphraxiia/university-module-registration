package za.ac.university.registration.model.enums;

/**
 * Represents the academic level of a module or student
 * Demonstrates enum with validation logic
 */
public enum ModuleLevel {

    FIRST_YEAR(1, "First Year", 100),
    SECOND_YEAR(2, "Second Year", 200),
    THIRD_YEAR(3, "Third Year", 300),
    HONOURS(4, "Honours", 700),
    MASTERS(5, "Masters", 800),
    DOCTORAL(6, "Doctoral", 900);

    private final int levelNumber;
    private final String displayName;
    private final int moduleCodePrefix;

    ModuleLevel(int levelNumber, String displayName, int moduleCodePrefix) {
        this.levelNumber = levelNumber;
        this.displayName = displayName;
        this.moduleCodePrefix = moduleCodePrefix;
    }

    public int getLevelNumber() {
        return levelNumber;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getModuleCodePrefix() {
        return moduleCodePrefix;
    }

    /**
     * Check if a student at this level can register for a module at the given level
     * Students can register for modules at their level or below
     */
    public boolean canRegisterFor(ModuleLevel moduleLevel) {
        return this.levelNumber >= moduleLevel.levelNumber;
    }
}
