# ViewModel Test Cases

This directory contains comprehensive unit tests for the ViewModels in the Student Notes Application.

## Test Structure

### Test Utilities
- **`TestDataFactory`**: Provides factory methods to create test data objects (Student, Teacher, Note, etc.)
- **`BaseViewModelTest`**: Base class that sets up coroutine testing environment

### ViewModel Tests

#### NoteViewModelTest
Tests for the `NoteViewModel` class covering:

**Test Coverage:**
- ✅ `loadNotesByStudent()` - Success and error scenarios
- ✅ `loadNotesForTeacher()` - Success and error scenarios  
- ✅ `loadNotesWithStudentsForTeacher()` - Success and error scenarios
- ✅ `loadNotesWithTeachersForStudent()` - Success and error scenarios
- ✅ `addNote()` - Success and error scenarios
- ✅ `getNoteById()` - Success and error scenarios
- ✅ `updateNoteMark()` - Success and error scenarios
- ✅ `clearOperationResult()` - State clearing
- ✅ Initial state validation
- ✅ OperationResult sealed class validation

**Key Test Scenarios:**
- Loading states are properly managed
- Repository errors are handled gracefully
- LiveData emissions are verified
- Success and error operations are tested

#### AuthViewModelTest
Tests for the `AuthViewModel` class covering:

**Test Coverage:**
- ✅ `login()` - Student authentication (success/error)
- ✅ `login()` - Teacher authentication (success/error)
- ✅ `login()` - Input validation (blank fields)
- ✅ `login()` - Invalid credentials handling
- ✅ `login()` - Unknown user type handling
- ✅ `login()` - Repository exception handling
- ✅ `logout()` - Session clearing
- ✅ `checkAuthStatus()` - Logged in user
- ✅ `checkAuthStatus()` - Logged out user
- ✅ `checkAuthStatus()` - Null user data handling
- ✅ Initial state validation
- ✅ AuthState sealed class validation

**Key Test Scenarios:**
- Authentication flow for both students and teachers
- Input validation and error handling
- User session management
- Auth state transitions

## Dependencies Used

The tests use the following testing libraries:
- **JUnit 4**: Core testing framework
- **Mockito**: Mocking framework for dependencies
- **Mockito Kotlin**: Kotlin-friendly Mockito extensions
- **Kotlinx Coroutines Test**: Testing coroutines and flows
- **Architecture Components Testing**: Testing LiveData and ViewModels

## Running the Tests

### From Android Studio
1. Right-click on the test file or test method
2. Select "Run 'TestName'"

### From Command Line
```bash
# Run all tests
./gradlew test

# Run specific test class
./gradlew test --tests "com.example.studentnotesapplication.ui.viewmodel.NoteViewModelTest"

# Run with coverage
./gradlew testDebugUnitTestCoverage
```

## Test Data

The `TestDataFactory` provides consistent test data:
- **Students**: With configurable roll numbers, emails, names
- **Teachers**: With configurable emails, names, avatars
- **Notes**: With configurable titles, descriptions, marks, relationships
- **NoteWithStudent/NoteWithTeacher**: Combined objects for relationship testing

## Best Practices Implemented

1. **Isolation**: Each test is independent and doesn't affect others
2. **Mocking**: External dependencies are mocked to isolate the ViewModel logic
3. **Coroutine Testing**: Proper coroutine test dispatcher setup
4. **LiveData Testing**: Using InstantTaskExecutorRule for synchronous testing
5. **Comprehensive Coverage**: Both success and error scenarios are tested
6. **Clear Test Names**: Descriptive test method names following Given-When-Then pattern
7. **Test Data Factory**: Reusable test data creation methods

## Future Enhancements

Consider adding tests for:
- Integration tests with real Room database
- UI tests with Espresso
- Performance tests for large data sets
- Edge cases and boundary conditions
