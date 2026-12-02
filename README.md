# YouTube Software Testing

**Course:** CEN 4072 - Software Testing  
**Instructor:** Dr. Deepa Devasenapathy  
**University:** Florida Gulf Coast University  
**Semester:** Fall 2026  
**Team Members:** Roy Batuman and Luis Peguero

## About the Project

For our final project, we developed an automated test suite
for YouTube using Selenium WebDriver and TestNG. Our goal
was to test commonly used YouTube features and verify that
they function as expected.

The project contains 8 test classes with 5 test cases each,
for a total of 40 automated tests. All classes are combined
and executed through a single testng.xml file.

## Tools Used

- Java
- Selenium WebDriver
- TestNG
- Maven
- IntelliJ IDEA
- Google Chrome
- GitHub

## Test Classes

| Class | Test Cases | Description |
|---|---|---|
| SearchTests | TC01-TC05 | Video and channel searches |
| VideoPlaybackTests | TC06-TC10 | Play, pause, resume, seek and mute |
| VideoSettingsTests | TC11-TC15 | Speed, quality, volume and display modes |
| VideoInformationTests | TC16-TC20 | Video title, description and sharing |
| ChannelTests | TC21-TC25 | Channel information and navigation |
| AuthenticationTests | TC26-TC30 | Sign-in and signed-out restrictions |
| NavigationTests | TC31-TC35 | Website and browser navigation |
| EndToEndTests | TC36-TC40 | Combined user workflows |

## How to Run

1. Clone or download the repository.
2. Open the project in IntelliJ IDEA.
3. Import the Maven dependencies from pom.xml.
4. Make sure Java and Google Chrome are installed.
5. Open testng.xml and run the complete test suite.

Each test class can also be executed individually.

## Test Results

The combined test suite was successfully executed with
the following results:

| Results | Count |
|---|---:|
| Total Tests | 40 |
| Passed | 40 |
| Failed | 0 |
| Skipped | 0 |
| Pass Rate | 100% |

Execution Time: 11 minutes and 23 seconds.

## Challenges

One of the main challenges of testing YouTube was dealing
with advertisements, promotional pop-ups, dynamic elements
and inconsistent page loading times.

We used explicit waits, element visibility checks and
different Selenium locators to handle these issues.

Since YouTube is a live website, execution times and
test results may vary between runs.


- Improve test execution time and reliability.
- Add tests for signed-in users and playlist management.
- Test YouTube on additional browsers.
