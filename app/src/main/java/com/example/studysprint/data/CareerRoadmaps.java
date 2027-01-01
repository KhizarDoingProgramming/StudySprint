package com.example.studysprint.data;
import java.util.ArrayList; import java.util.List;
/** Career roadmaps for CS and BBA. Guidance only: no job promises. */
public final class CareerRoadmaps {
    private CareerRoadmaps() {}
    public static final class Roadmap {
        public final String degree,title,skills,courses,projects,portfolio,interview,tools,milestones;
        Roadmap(String d,String t,String s,String c,String p,String pf,String i,String tl,String m){
            degree=d;title=t;skills=s;courses=c;projects=p;portfolio=pf;interview=i;tools=tl;milestones=m;}
    }
    private static final List<Roadmap> ALL = build();
    public static List<Roadmap> all() { return ALL; }
    public static List<Roadmap> forDegree(String degree) {
        List<Roadmap> out=new ArrayList<>();
        for (Roadmap r: ALL) if (r.degree.equals(degree)) out.add(r);
        return out;
    }
    private static List<Roadmap> build(){
        List<Roadmap> l=new ArrayList<>();
        String CS="CS",BBA="BBA";
        l.add(new Roadmap(CS,"Frontend Developer","HTML, CSS, JavaScript, React or Vue, TypeScript, responsive design, accessibility",
            "freeCodeCamp Responsive Web Design + JavaScript; CS50 for fundamentals",
            "Personal portfolio, e-commerce UI clone, dashboard with real API data",
            "Live deployed projects with screenshots and GitHub READMEs",
            "DOM, closures, event loop, CSS layout, React state questions",
            "VS Code, Git/GitHub, Chrome DevTools, Figma basics",
            "Sem 3: JS fluency · Sem 5: framework + 3 projects · Sem 7: internship applications"));
        l.add(new Roadmap(CS,"Backend Developer","Node.js/Java/Python, REST APIs, SQL + NoSQL, auth, caching, testing",
            "CS50, freeCodeCamp APIs, database systems course",
            "REST API with auth + tests, chat backend, payment-demo integration",
            "API docs (Postman collection), architecture diagram in README",
            "HTTP, indexing, transactions, scaling basics, system design intro",
            "Postman, Docker, PostgreSQL, Redis",
            "Sem 3: SQL · Sem 5: full API project · Sem 7: deploy + monitor"));
        l.add(new Roadmap(CS,"Full-Stack Developer","Frontend + backend + databases + deployment",
            "freeCodeCamp full stack path, CS50 Web",
            "Complete product: auth, CRUD, payments demo, admin panel",
            "One flagship live product beats five tutorials",
            "End-to-end request lifecycle, security basics, DSA",
            "Git, Docker, Vercel/Render, PostgreSQL",
            "Sem 4: first full app · Sem 6: flagship product · Sem 8: FYP as portfolio"));
        l.add(new Roadmap(CS,"Android Developer","Java/Kotlin, Android SDK, RecyclerView, SQLite/Room, REST, Material design",
            "Android Basics (Google), Java OOP course",
            "Study planner app, API-driven app, offline-first notes app",
            "Play Store listing or GitHub releases with screenshots",
            "Activity lifecycle, threading, memory leaks, architecture",
            "Android Studio, Git, Firebase console",
            "Sem 4: Java fluency · Sem 6: published-quality app · Sem 7: internship"));
        l.add(new Roadmap(CS,"AI/ML Engineer","Python, maths/statistics, ML algorithms, deep learning basics, data handling",
            "CS50 AI, Andrew Ng ML specialisation (audit), Kaggle micro-courses",
            "Classifier with evaluation report, chatbot, recommendation demo",
            "Notebooks with clear results + deployed demo",
            "Bias/variance, metrics, gradient descent, model evaluation",
            "Python, Jupyter, scikit-learn, TensorFlow/PyTorch, Git",
            "Sem 4: Python+stats · Sem 6: ML projects · Sem 8: research/FYP"));
        l.add(new Roadmap(CS,"Data Analyst","SQL, Excel, Python (pandas), visualisation, statistics",
            "Khan Academy statistics, freeCodeCamp data analysis",
            "Dashboard from public dataset, SQL case study",
            "Published dashboards + insight write-ups",
            "Joins, window functions, A/B test basics",
            "Excel, SQL, Power BI/Tableau, Python",
            "Sem 3: Excel+SQL · Sem 5: dashboards · Sem 7: internship"));
        l.add(new Roadmap(CS,"Data Scientist","Statistics, ML, Python, experimentation, storytelling",
            "CS50, statistics + ML courses, Kaggle",
            "End-to-end ML case study with business framing",
            "Blog-style project reports",
            "Probability, regression, model selection",
            "Python, SQL, Jupyter, Git",
            "Sem 5: stats depth · Sem 7: ML portfolio · Sem 8: FYP"));
        l.add(new Roadmap(CS,"Cybersecurity Analyst","Networking, Linux, security fundamentals, OWASP, scripting",
            "Cisco Networking Academy, TryHackMe learning paths",
            "Home lab write-ups, CTF participation, vuln report on own app",
            "Write-ups showing methodology, not just flags",
            "TCP/IP, common attacks/defences, incident response basics",
            "Linux, Wireshark, Burp Suite, Nmap",
            "Sem 4: networking · Sem 6: labs/CTFs · Sem 7: cert attempt (e.g. Security+)"));
        l.add(new Roadmap(CS,"Cloud Engineer","Linux, networking, AWS/Azure fundamentals, IaC, containers",
            "AWS Skill Builder, Microsoft Learn",
            "Deploy app with CI/CD, serverless demo",
            "Architecture diagrams + cost notes",
            "VPC, IAM, scaling, reliability basics",
            "AWS/Azure console, Docker, Terraform basics, Git",
            "Sem 5: cloud fundamentals · Sem 7: associate-level cert prep"));
        l.add(new Roadmap(CS,"DevOps Engineer","Linux, CI/CD, containers, Kubernetes basics, monitoring, scripting",
            "Microsoft Learn DevOps, Docker/Kubernetes tutorials",
            "Pipeline for a real app, infrastructure as code demo",
            "Public pipeline configs + runbooks",
            "Git workflows, deployment strategies, observability",
            "GitHub Actions, Docker, Kubernetes, Prometheus basics",
            "Sem 5: Linux+Git · Sem 7: pipelines in production-like setup"));
        l.add(new Roadmap(CS,"Software Engineer","DSA, OOP, databases, OS/networks fundamentals, clean code, testing",
            "CS50, Abdul Bari algorithms, Gate Smashers core subjects",
            "Well-tested projects across semesters",
            "GitHub with consistent history and READMEs",
            "DSA patterns, OOP design, DBMS/OS/CN core questions",
            "Git, IDE of choice, Postman, Docker basics",
            "Every sem: one project · Sem 7: mock interviews weekly"));
        l.add(new Roadmap(CS,"QA Engineer","Testing types, test design, automation (Selenium/Appium), API testing, bug reporting",
            "freeCodeCamp testing resources, Postman learning",
            "Test plan + automated suite for an open-source app",
            "Sample bug reports and test cases",
            "SDLC/STLC, equivalence partitioning, regression strategy",
            "Selenium, Postman, Jira, Git",
            "Sem 5: manual testing · Sem 7: automation portfolio"));
        l.add(new Roadmap(BBA,"Financial Analyst","Financial statements, Excel modelling, valuation basics, accounting",
            "CFI free courses, Khan Academy finance",
            "Company ratio analysis, DCF model of a listed firm",
            "Excel models with assumptions documented",
            "Three statements linkages, WACC, valuation methods",
            "Excel, financial databases, presentation tools",
            "Sem 4: accounting fluency · Sem 6: modelling · Sem 7: internship"));
        l.add(new Roadmap(BBA,"Accountant","Financial + cost accounting, taxation basics, accounting software, audit basics",
            "Accounting courses, Excel for accountants",
            "Complete bookkeeping cycle for a mock business",
            "Sample financial statements you prepared",
            "Debit/credit rules, adjustments, ratios",
            "Excel, QuickBooks/Tally basics",
            "Sem 3: core accounting · Sem 6: software fluency · Sem 7: firm internship"));
        l.add(new Roadmap(BBA,"Marketing Specialist","Consumer behaviour, digital marketing, content, analytics, branding",
            "HubSpot Academy, Google Digital Garage",
            "Run a real social page campaign with metrics report",
            "Campaign case studies with numbers",
            "STP, 4Ps, funnel metrics, campaign planning",
            "Meta Business Suite, Google Analytics, Canva",
            "Sem 4: marketing core · Sem 6: live campaign · Sem 7: agency internship"));
        l.add(new Roadmap(BBA,"HR Specialist","Recruitment, training, performance management, labour law basics, HRIS",
            "OpenLearn HR courses, SHRM resources",
            "Mock recruitment drive plan, training needs analysis",
            "Sample JD, interview scorecards, policy drafts",
            "Hiring process, appraisal methods, conflict handling",
            "Excel, HRIS basics, LinkedIn Recruiter awareness",
            "Sem 5: HR core · Sem 7: internship in HR dept"));
        l.add(new Roadmap(BBA,"Business Analyst","Requirements gathering, process mapping, Excel/SQL basics, stakeholder communication",
            "Business analysis foundations, Excel + SQL basics",
            "Process improvement case study with data",
            "Requirement docs and process diagrams",
            "Use cases, gap analysis, prioritisation",
            "Excel, Visio/draw.io, Jira, SQL basics",
            "Sem 5: analysis tools · Sem 7: project/internship"));
        l.add(new Roadmap(BBA,"Operations Manager","Operations, quality, inventory, process improvement, supply basics",
            "Operations management courses, Lean basics",
            "Process mapping + bottleneck analysis of a local business",
            "Improvement proposals with estimated impact",
            "EOQ, JIT, quality tools, capacity planning",
            "Excel, process mapping tools",
            "Sem 4: operations core · Sem 7: plant/ops internship"));
        l.add(new Roadmap(BBA,"Project Manager","Planning, scheduling, risk, stakeholder management, Agile basics",
            "Google Project Management certificate resources, OpenLearn",
            "Plan and run a real student/society project with a charter + Gantt",
            "Project artefacts: charter, risk log, lessons learned",
            "Critical path, scope creep, risk responses",
            "MS Project/Trello/Asana, Excel",
            "Sem 5: PM fundamentals · Sem 7: lead a real project"));
        l.add(new Roadmap(BBA,"Supply Chain Analyst","Logistics, inventory, procurement, Excel/data analysis",
            "Supply chain courses (NPTEL/OpenLearn)",
            "Inventory analysis case, supplier comparison",
            "Data-backed recommendations report",
            "Bullwhip effect, safety stock, Incoterms basics",
            "Excel, ERP awareness (SAP basics)",
            "Sem 5: SCM core · Sem 7: logistics internship"));
        l.add(new Roadmap(BBA,"Business Development Executive","Sales process, negotiation, market research, CRM, presentation",
            "HubSpot sales courses, communication skills",
            "Market entry pitch deck for a real product",
            "Pitch decks and outreach samples",
            "Qualifying leads, objection handling, pipeline stages",
            "CRM basics (HubSpot), Excel, PowerPoint",
            "Sem 5: sales fundamentals · Sem 7: BD internship"));
        l.add(new Roadmap(BBA,"Entrepreneur","Idea validation, business model, finance basics, marketing, pitching",
            "Entrepreneurship courses, YC startup resources (free)",
            "MVP + first real customers, however small",
            "Pitch deck, traction numbers, lessons log",
            "Unit economics, MVP, market sizing",
            "Excel, Canva, social platforms, basic bookkeeping",
            "Sem 4: validate idea · Sem 6: MVP · Sem 8: launch or pivot with data"));
        l.add(new Roadmap(BBA,"Management Consultant","Structured problem solving, case analysis, Excel, presentation, industry research",
            "Case interview prep resources, Excel modelling",
            "Written case analyses of real companies",
            "Slide decks with clear recommendations",
            "MECE, profitability framework, market sizing",
            "Excel, PowerPoint, research databases",
            "Sem 6: case practice weekly · Sem 7: consulting internship hunt"));
        return l;
    }
}
