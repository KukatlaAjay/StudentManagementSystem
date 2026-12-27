
import { Component, signal, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Student, StudentService } from './student.service';

@Component({
  selector: 'app-root',
  imports: [FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  // Student data from PostgreSQL
  students = signal<Student[]>([]);

  // Loading status
  loading = signal(false);

  // Form visibility
  showForm = signal(false);

  // Form fields
  fullName = '';
  email = '';
  course = '';
  age: number | null = null;

  // Search
  searchTerm = '';

  // Edit student
  editingStudentId: number | null = null;

  // Error and success messages
  errorMessage = signal('');
  successMessage = signal('');

  constructor(private studentService: StudentService) {}

  // Load students when application starts
  ngOnInit(): void {
    this.loadStudents();
  }

  // Get all students from backend
  loadStudents(): void {
    this.loading.set(true);

    this.studentService.getAllStudents().subscribe({
      next: (data) => {
        this.students.set(data);
        this.loading.set(false);
      },
      error: (error) => {
        console.error('Error loading students:', error);
        this.errorMessage.set(
          'Unable to load students. Please check whether the backend is running.'
        );
        this.loading.set(false);
      }
    });
  }

  // Open form
  openForm(): void {
    this.editingStudentId = null;
    this.resetForm();
    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  // Close form
  closeForm(): void {
    this.showForm.set(false);
    this.editingStudentId = null;
    this.resetForm();
    this.errorMessage.set('');
  }

  // Reset form fields
  resetForm(): void {
    this.fullName = '';
    this.email = '';
    this.course = '';
    this.age = null;
  }

  // Add or Update Student
  addStudent(): void {

    // Validate Full Name
    if (!this.fullName.trim() || this.fullName.trim().length < 2) {
      this.errorMessage.set('Name must contain at least 2 characters.');
      return;
    }

    // Validate Email
    const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

    if (!this.email.trim() || !emailPattern.test(this.email.trim())) {
      this.errorMessage.set('Please enter a valid email address.');
      return;
    }

    // Check Duplicate Email
    const emailExists = this.students().some(student =>
      student.email.toLowerCase() === this.email.trim().toLowerCase() &&
      student.id !== this.editingStudentId
    );

    if (emailExists) {
      this.errorMessage.set('This email address is already registered.');
      return;
    }

    // Validate Course
    if (!this.course.trim()) {
      this.errorMessage.set('Course is required.');
      return;
    }

    // Validate Age
    if (
      this.age === null ||
      !Number.isInteger(Number(this.age)) ||
      this.age < 16 ||
      this.age > 100
    ) {
      this.errorMessage.set(
        'Age must be a whole number between 16 and 100.'
      );
      return;
    }

    this.errorMessage.set('');

    // Prepare student data
    const studentData = {
      fullName: this.fullName.trim(),
      email: this.email.trim(),
      course: this.course.trim(),
      age: Number(this.age)
    };

    // Update existing student
    if (this.editingStudentId !== null) {

      const id = this.editingStudentId;

      this.studentService.updateStudent(id, studentData).subscribe({
        next: (updatedStudent) => {
          this.students.update(list =>
            list.map(student =>
              student.id === id ? updatedStudent : student
            )
          );

          this.successMessage.set('Student updated successfully!');
          this.closeForm();
        },
        error: (error) => {
          console.error('Update error:', error);
          this.errorMessage.set(
            error.error?.message || 'Unable to update student.'
          );
        }
      });

    } else {

      // Add new student
      this.studentService.addStudent(studentData).subscribe({
        next: (savedStudent) => {
          this.students.update(list => [...list, savedStudent]);

          this.successMessage.set('Student added successfully!');
          this.closeForm();
        },
        error: (error) => {
          console.error('Add error:', error);
          this.errorMessage.set(
            error.error?.message || 'Unable to add student. Check the email address.'
          );
        }
      });
    }
  }

  // Calculate total unique courses
  getTotalCourses(): number {
    return new Set(
      this.students().map(student =>
        student.course.toLowerCase()
      )
    ).size;
  }

  // Search students
  filteredStudents(): Student[] {
    const search = this.searchTerm.toLowerCase().trim();

    return this.students().filter(student =>
      student.fullName.toLowerCase().includes(search) ||
      student.email.toLowerCase().includes(search)
    );
  }

  // Edit student
  editStudent(student: Student): void {
    this.editingStudentId = student.id;

    this.fullName = student.fullName;
    this.email = student.email;
    this.course = student.course;
    this.age = student.age;

    this.errorMessage.set('');
    this.successMessage.set('');
    this.showForm.set(true);
  }

  // Delete student
  deleteStudent(id: number): void {

    const confirmed = confirm(
      'Are you sure you want to delete this student?'
    );

    if (confirmed) {
      this.studentService.deleteStudent(id).subscribe({
        next: () => {
          this.students.update(list =>
            list.filter(student => student.id !== id)
          );

          this.successMessage.set('Student deleted successfully!');
        },
        error: (error) => {
          console.error('Delete error:', error);
          this.errorMessage.set('Unable to delete student.');
        }
      });
    }
  }
}
