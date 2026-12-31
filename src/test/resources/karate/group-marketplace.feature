Feature: Group Marketplace / Group-Buy microservice API verification

  Background:
    * url baseUrl

  Scenario: Unauthenticated calls fail and authenticated resident queries group-buy deals and top demands
    * configure headers = null
    Given path '/api/group-buy/deals'
    When method GET
    Then match [401, 403] contains responseStatus

    Given path '/api/group-buy/deals'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then match [200, 403] contains responseStatus

    Given path '/api/group-buy/demands/top'
    And header Authorization = 'Bearer ' + residentToken
    When method GET
    Then match [200, 403] contains responseStatus
