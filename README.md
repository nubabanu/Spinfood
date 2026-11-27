# Spinfood

A desktop app that plans a running dinner. Guests register alone or as a pair; every pair cooks one course at home and eats the other two somewhere else. The app forms the pairs, puts three pairs together for every course and keeps the ways between the kitchens short.

University software project (Philipps-Universität Marburg, 2024), built in a team. Java, Swing, JUnit 5.

## How the matching works

- **Pairs.** People who registered alone are matched greedily, those with a kitchen first with those without. The organiser ranks three criteria: food preference, age difference and gender mix. A meat eater is never paired with a vegetarian or a vegan.
- **Groups.** Pairs are clustered nine at a time by a weighted score (food, age, gender, path length) and then spread over starter, main course and dessert, ordered by the distance to the after-party. No kitchen is used more often than allowed.
- **Cancellations.** When a guest or a pair drops out, the plan is repaired from the waiting list.
- **On the sample list** of 237 registrations it forms 152 pairs and 144 groups, 48 per course.

## My part

Group formation, kitchen usage, path length and the group metrics, the handling of cancellations, the tests of the group algorithm, and the screen for changing groups by hand with undo and redo.

## Run it

Open the project in IntelliJ IDEA with Java 21 or later and start `src/Controller/Main.java`.
