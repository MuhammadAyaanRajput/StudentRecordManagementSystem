package com.sms.alg;

import java.util.*;

public class CourseGraph {

    private Map<String, List<String>> courseAdjacencyList = new HashMap<>();

    public CourseGraph() {}

    public void addEdge(String course, String prereq) {
        courseAdjacencyList.computeIfAbsent(course, k -> new ArrayList<>());
        courseAdjacencyList.get(course).add(prereq);
        courseAdjacencyList.computeIfAbsent(prereq, k -> new ArrayList<>());
    }

    public List<String> bfs(String start) {
        List<String> traversalOrder = new ArrayList<>();
        Queue<String> courseQueue = new LinkedList<>();
        Set<String> visitedCourses = new HashSet<>();
        courseQueue.add(start);
        visitedCourses.add(start);

        while (!courseQueue.isEmpty()) {
            String currentCourse = courseQueue.poll();
            traversalOrder.add(currentCourse);

            for (String prereq : courseAdjacencyList.getOrDefault(currentCourse, Collections.emptyList())) {
                if (!visitedCourses.contains(prereq)) {
                    visitedCourses.add(prereq);
                    courseQueue.add(prereq);
                }
            }
        }
        return traversalOrder;
    }

    public List<String> dfs(String start) {
        List<String> traversalOrder = new ArrayList<>();
        Set<String> visitedCourses = new HashSet<>();
        dfsRec(start, visitedCourses, traversalOrder);
        return traversalOrder;
    }

    private void dfsRec(String currentCourse, Set<String> visitedCourses, List<String> traversalOrder) {
        visitedCourses.add(currentCourse);
        traversalOrder.add(currentCourse);

        for (String prereq : courseAdjacencyList.getOrDefault(currentCourse, Collections.emptyList())) {
            if (!visitedCourses.contains(prereq)) {
                dfsRec(prereq, visitedCourses, traversalOrder);
            }
        }
    }

    public List<String> topologicalSort() {
        Set<String> visitedCourses = new HashSet<>();
        Stack<String> courseStack = new Stack<>();
        Set<String> recursionStack = new HashSet<>();
        for (String course : courseAdjacencyList.keySet()) {
            if (!visitedCourses.contains(course)) {
                if (!dfsTopo(course, visitedCourses, courseStack, recursionStack)) {
                    return new ArrayList<>();
                }
            }
        }

        List<String> courseOrder = new ArrayList<>();
        while (!courseStack.isEmpty()) {
            courseOrder.add(courseStack.pop());
        }
        return courseOrder;
    }

    private boolean dfsTopo(String currentCourse, Set<String> visitedCourses,
                            Stack<String> courseStack, Set<String> recursionStack) {
        visitedCourses.add(currentCourse);
        recursionStack.add(currentCourse);

        for (String prereq : courseAdjacencyList.getOrDefault(currentCourse, Collections.emptyList())) {
            if (recursionStack.contains(prereq)) {
                return false;
            }
            if (!visitedCourses.contains(prereq)) {
                if (!dfsTopo(prereq, visitedCourses, courseStack, recursionStack)) {
                    return false;
                }
            }
        }

        recursionStack.remove(currentCourse);
        courseStack.push(currentCourse);
        return true;
    }

    public boolean hasCycle() {
        List<String> topoOrder = topologicalSort();
        return topoOrder.size() != courseAdjacencyList.size();
    }
}
