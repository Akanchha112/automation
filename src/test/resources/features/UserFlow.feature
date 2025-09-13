Feature: User Flow Automation

  Scenario Outline: Create and send 10 cards for a user and capture send API time
    Given I open the application
    And I login with phone "<phone>"
    When I create 10 random cards
    And I click send and capture API time
#    Then I save the result to Excel

    Examples:
      | phone      |
#      | 6005474116 |
#      | 6006139996 |
      | 6006214749 |
#      | 6006632143 |
#      | 9999990002   |
    # ... add up to 100 phones
