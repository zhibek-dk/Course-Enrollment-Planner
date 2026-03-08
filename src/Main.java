import java.util.HashMap;
import java.util.HashSet;
import java.util.Scanner;

    public class Main {
        //check that course/prereq/student name contains only letters, numbers or _
        private static boolean isValid(String name) {
            return name!= null && !name.isEmpty() && name.matches("[A-Za-z0-9_]+");
        } //help menu with all available commands
    private static String help() {
        return "HELP\n" + "ADD_COURSE <C>\n" +
                "ADD_PREREQ <C> <P>\n" +
                "PREREQS <C>\n" +
                "COMPLETE <student> <C>\n" +
                "DONE <student>\n" +
                "CAN_TAKE <student> <C>\n" +
                "MISSING <student> <C>\n"+
                "PLAN <student>\n"+
                "EXIT\n";
    }
    //adds new course to the system
    private static void addCourse(String[] partsOfI, HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {//this part in every method added to check if user wrote course/prereq/student name
            System.out.println("Missing course name. Try again.");
            return;
        }
        String course = partsOfI[1];
        if (!isValid(course)) {
            System.out.println("Invalid course name. Use only letters, digits, or underscore.");
            return;
        }
        if (prereqs.putIfAbsent(course, new HashSet<>()) == null) {
            System.out.println("Added course: " + course);
        } else
            System.out.println("Course already exists: " + course);
        }
    //adds prerequisite P to course C
    private static void addPrereq(String[] partsOfI, HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {
            System.out.println("Missing course and prereq name. Try again.");
            return;
        } else if (partsOfI.length < 3) {
            System.out.println("Missing prereq name. Try again.");
            return;
        }
        String course = partsOfI[1];
        String prereq = partsOfI[2];
        if (!isValid(course) || !isValid(prereq)) {
            System.out.println("Invalid name(s). Use only letters, digits, or underscore.");
            return;
        }
        if (prereq.equals(course)) {
            System.out.println("A course cannot be its own prerequisite.");
            return;
        }
        prereqs.putIfAbsent(course, new HashSet<>());
        prereqs.putIfAbsent(prereq, new HashSet<>());
        if (prereqs.get(prereq).contains(course)) {
            System.out.println("Warning: Potential cycle. Prereq is not added.");
            return;
        }
        prereqs.get(course).add(prereq);
        System.out.println("Added prereq: " + prereq + " -> " + course);
    }
    //all prerequisites of a course
    private static void prereqs(String[] partsOfI, HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {
            System.out.println("Missing course name. Try again.");
            return;
        }
        String course = partsOfI[1];
        if (!isValid(course)) {
            System.out.println("Invalid course name. Use only letters, digits, or underscore.");
            return;}
        if (!prereqs.containsKey(course)) {
            System.out.println("Course not found.");
            return;
        }
        System.out.println("Prereqs for " + course + ": " + prereqs.get(course));
    }
    //marks course as completed for a student
    private static void complete(String[] partsOfI, HashMap<String, HashSet<String>> completed) {
        if (partsOfI.length < 2) {
            System.out.println("Missing student and course name. Try again.");
            return;
        } else if (partsOfI.length < 3) {
            System.out.println("Missing course name. Try again.");
            return;
        }
        String student = partsOfI[1];
        String course = partsOfI[2];
        if (!isValid(course) || !isValid(student)) {
            System.out.println("Invalid name(s). Use only letters, digits, or underscore.");
            return;
        }
        completed.putIfAbsent(student, new HashSet<>());
        completed.get(student).add(course);
        System.out.println(student + " completed " + course);
    }
    //all courses completed by a student
    private static void done(String[] partsOfI, HashMap<String, HashSet<String>> completed) {
        if (partsOfI.length < 2) {
            System.out.println("Missing student's name. Try again.");
            return;
        }
        String student = partsOfI[1];
        if (!completed.containsKey(student)) {
            System.out.println("No record");
        } else {
            System.out.println(student + " completed: " + completed.get(student));
        }
    }
    //checks whether a student can take a course
    private static void canTake(String[] partsOfI, HashMap<String, HashSet<String>> completed, HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {
            System.out.println("Missing student's name. Try again.");
            return;
        } else if (partsOfI.length < 3) {
            System.out.println("Missing course name. Try again.");
            return;
        }
        String student = partsOfI[1];
        String course = partsOfI[2];
        if (!prereqs.containsKey(course) || prereqs.get(course).isEmpty()) {
            System.out.println("YES");
            return;
        }
        HashSet<String> done = completed.getOrDefault(student, new HashSet<>());
        if(done.containsAll(prereqs.get(course))) {
            System.out.println("YES");
        }else{
            System.out.println("NO");
        }
    }
    //prereqs for course that are not yet completed
    private static void missing(String[] partsOfI, HashMap<String, HashSet<String>> completed,HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {
            System.out.println("Missing student name. Try again.");
            return;
        } else if (partsOfI.length < 3) {
            System.out.println("Missing course name. Try again.");
            return;
        }
        String student = partsOfI[1];
        String course  = partsOfI[2];
        if (!prereqs.containsKey(course)) {
            System.out.println("Course not found.");
            return;
        }
        HashSet<String> done= completed.getOrDefault(student, new HashSet<>());
        HashSet<String> missing= new HashSet<>(prereqs.get(course));
        missing.removeAll(done);
        if (missing.isEmpty()) {
            System.out.println(student + " has all prereqs for " + course);
        } else {
            System.out.println("Missing prereqs for " + student + " to take " + course + ": " + missing);
        }
    }
    //suggests courses student can take
    private static void plan(String[] partsOfI, HashMap<String, HashSet<String>> completed,HashMap<String, HashSet<String>> prereqs) {
        if (partsOfI.length < 2) {
            System.out.println("Missing student name. Try again.");
            return;
        }
        String student = partsOfI[1];
        HashSet<String> done= completed.getOrDefault(student, new HashSet<>());
        HashSet<String> suggestions = new HashSet<>();
        for (String course : prereqs.keySet()) {
            if (done.contains(course)) continue;
            if (done.containsAll(prereqs.get(course))) {
                suggestions.add(course);
            }
        }
        if (suggestions.isEmpty()) {
            System.out.println("No courses available for " + student + " right now");
        } else {
            System.out.println("Courses " + student + " can take now: " + suggestions);
        }
    }
    public static void main(String[] args) {
        HashMap<String, HashSet<String>> prereqs = new HashMap<>();// course -> its prereqs
        HashMap<String, HashSet<String>> completed = new HashMap<>();// student -> completed courses
        Scanner scanner = new Scanner(System.in);
        System.out.println("Course Enrollment Planner - Commands:\n"+help());
        while (true) {
            System.out.print(">");
            String input=scanner.nextLine().trim();
            if (input.isEmpty()) continue;// skip empty lines
            String[] partsOfI=input.split("\\s+");//split input into command and arguments
            String command=partsOfI[0].toUpperCase();//commands are case-insensitive
            switch (command) {
                case "HELP":
                    System.out.println(help());
                    break;
                case "ADD_COURSE":
                    addCourse(partsOfI,prereqs);
                    break;
                case "ADD_PREREQ":
                    addPrereq(partsOfI,prereqs);
                    break;
                case "PREREQS":
                    prereqs(partsOfI,prereqs);
                    break;
                case"COMPLETE":
                    complete(partsOfI,completed);
                    break;
                case "DONE":
                    done(partsOfI,completed);
                    break;
                case "CAN_TAKE":
                    canTake(partsOfI,completed,prereqs);
                    break;
                case"MISSING":
                    missing(partsOfI,completed,prereqs);
                    break;
                case"PLAN":
                    plan(partsOfI,completed,prereqs);
                    break;
                case "EXIT":
                    System.out.println("Ok. Goodbye!");
                    return;
                default:
                    System.out.println("Unknown command.");
            }
        }
    }
}
