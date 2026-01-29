package com.sms.manager;

import com.sms.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseBST {

    class Node {
        Course course;
        Node left, right;

        Node(Course course) {
            this.course = course;
        }
    }

    private Node root;

    public void insert(Course course) {
        root = insertHelper(root, course);
    }

    private Node insertHelper(Node root, Course course) {
        if (root == null) return new Node(course);

        int cmp = course.getCode().compareToIgnoreCase(root.course.getCode());
        if (cmp < 0) root.left = insertHelper(root.left, course);
        else if (cmp > 0) root.right = insertHelper(root.right, course);
        // duplicate codes are ignored
        return root;
    }

    public Course search(String code) {
        return searchHelper(root, code);
    }

    private Course searchHelper(Node root, String code) {
        if (root == null) return null;

        int cmp = code.compareToIgnoreCase(root.course.getCode());
        if (cmp == 0) return root.course;
        else if (cmp < 0) return searchHelper(root.left, code);
        else return searchHelper(root.right, code);
    }

    public void remove(String code) {
        root = removeHelper(root, code);
    }

    private Node removeHelper(Node root, String code) {
        if (root == null) return null;

        int cmp = code.compareToIgnoreCase(root.course.getCode());
        if (cmp < 0) root.left = removeHelper(root.left, code);
        else if (cmp > 0) root.right = removeHelper(root.right, code);
        else {
            if (root.left == null) return root.right;
            else if (root.right == null) return root.left;
            else {
                root.course = successor(root.right);
                root.right = removeHelper(root.right, root.course.getCode());
            }
        }
        return root;
    }

    private Course successor(Node root) {
        while (root.left != null) root = root.left;
        return root.course;
    }

    public List<Course> inOrder() {
        List<Course> courses = new ArrayList<>();
        inOrderHelper(root, courses);
        return courses;
    }

    private void inOrderHelper(Node root, List<Course> courses) {
        if (root == null) return;
        inOrderHelper(root.left, courses);
        courses.add(root.course);
        inOrderHelper(root.right, courses);
    }
}
