Feature: Login Functionality

Here are the test cases in pure Gherkin format for the user story:

Feature: Return output starting from 'Feature:'
Scenario 1: Valid input
Given the input is "Feature: Test"
Then the output is "Feature: Test"

Scenario 2: Input starts with 'Feature:'
Given the input is "   Feature: Test"
Then the output is "Feature: Test"

Scenario 3: Input does not start with 'Feature:'
Given the input is "This is a test"
Then the output is ""

Scenario 4: Input is empty
Then the output is ""

Scenario 5: Input has multiple lines
Given the input is "This is a test
Feature: Test"
Then the output is "Feature: Test"

Scenario 6: Input has leading and trailing spaces
Given the input is "   Feature: Test   "
Then the output is "Feature: Test"

Scenario 7: Input has special characters
Given the input is "Feature: Test!"
Then the output is "Feature: Test!"

Scenario 8: Input has numbers
Given the input is "Feature: Test123"
Then the output is "Feature: Test123"

Scenario 9: Input has multiple 'Feature:' lines
Given the input is "Feature: Test1
Feature: Test2"
Then the output is "Feature: Test1
Feature: Test2"

Scenario 10: Input has 'Feature:' in the middle
Given the input is "This is a test
Feature: Test"
Then the output is "Feature: Test"