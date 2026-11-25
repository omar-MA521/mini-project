Michaels user stories:

- As a student who is searching for internships/opportunities, I'd like student opportunities to be visible in the application so I can stay up to date on available jobs in my area and apply quickly.
 occasional- As a student who arrives very late/misses lectures, I'd like to be able to set a reminder on my phone for lectures through the application so that I could arrive to lectures on time.


- As a student who regularly runs out of mobile data, I'd want to be able to view my timetable without wifi so I can always see when my lectures are.
Acceptance criteria:
* Given Michael has no internet connection, when he opens his timetable, then the application shows the latest saved timetable along with the message “Offline viewing - last saved at [time]”
* Given Michael has an internet connection, when he opens his timetable, then the application would fetch the data from the UoL server along with a small note at the top “Connected - synced”



- As a student who occasionally enters the wrong room, I want to be notified when I check in to the wrong room so that I can realise my mistake early and still get to the correct room on time. 
Acceptance criteria:
* Given Michael enters the right room, when he checks in, then the app does not alert and the check in proceeds as usual. 
* Given Michael has no lectures for x day, when he checks in, then the app reminds him “friendly reminder: you have no lecture scheduled at this time”
* Given Michael enters the wrong room, when he checks in, then app alerts him with a message "It seems you may be in the wrong room, you have a lecture in room XYZ, you're currently in room ABC" 





/////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
User Stories – Yassen
Persona: Year 3 Chemical Eng student, University of Leeds

User Story 1: See attendance
As a Year 3 Chemical Eng student who wants to attend every lecture and lab, I want to see my attendance on the app so that I know whether I'm missing any sessions.

Acceptance criteria

Given I am logged in, when I open the app, then my attendance is visible.
Given I have lectures and labs, when I view attendance, then both are shown.
Given I am on a mobile phone, when I open attendance, then it is readable and usable one-handed.

User Story 2: See attendance stage
As a student who wants good grades, I want to see what stage I'm at in terms of attendance so that I know if I'm on track.

Acceptance criteria

Given I have attended some sessions, when I view attendance, then my current attendance stage is shown.
Given I attend or miss a session, when the record updates, then my stage updates to match.
Given I check the app before a lecture, when I open it, then I can see my stage without extra steps.

User Story 3: Quick morning check
As a student who checks the app one-handed on my phone in the early morning, I want to reach my attendance in a couple of taps so that I can check it before my lecture.

Acceptance criteria

Given I am holding my phone in one hand, when I open attendance, then all key controls are reachable with my thumb.
Given I have a weak connection, when I open attendance, then it loads without errors.
Given I am in a hurry, when I open the app, then I can reach attendance in no more than two taps.

User Story 4: Gaps between lectures
As a student who dislikes big gaps between lectures, I want to see the gaps in my day so that I can plan around them instead of losing the time.

Acceptance criteria

Given I have a timetable, when I view my day, then the gaps between sessions are shown.
Given a gap exists, when I view it, then its start time, end time and length are shown.
Given my timetable changes, when I reopen the app, then the gaps update to match.

////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////////
