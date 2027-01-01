package com.example.studysprint.data;
import java.util.ArrayList; import java.util.List;
/**
 * Built-in practice questions written for StudySprint (not copied from any
 * university paper). Students can add their own custom questions in-app.
 */
public final class QuestionBank {
    private QuestionBank() {}
    public static final class Question {
        public final String degree,subject,topic,question,explanation;
        public final String[] options; public final int correctIndex;
        Question(String d,String s,String t,String q,String[] o,int c,String e){
            degree=d;subject=s;topic=t;question=q;options=o;correctIndex=c;explanation=e;}
    }
    private static final List<Question> Q = build();
    public static List<Question> questions() { return Q; }
    private static void add(List<Question> l,String d,String s,String t,String q,
                            String a,String b,String c,String dd,int correct,String e){
        l.add(new Question(d,s,t,q,new String[]{a,b,c,dd},correct,e));}
    private static List<Question> build(){
        List<Question> l=new ArrayList<>(); String CS="CS",BBA="BBA";
        // CS
        add(l,CS,"Database Systems","Normalization","A table is in 2NF when it is in 1NF and…",
            "It has no transitive dependencies","Every non-key attribute depends on the whole primary key",
            "It has a foreign key","All values are numeric",1,
            "2NF removes partial dependencies: non-key attributes must depend on the entire composite key.");
        add(l,CS,"Database Systems","SQL","Which SQL clause filters groups after GROUP BY?",
            "WHERE","ORDER BY","HAVING","LIMIT",2,"HAVING filters aggregated groups; WHERE filters rows before grouping.");
        add(l,CS,"Database Systems","Keys","A candidate key is…",
            "Any foreign key","A minimal set of attributes that uniquely identifies a row",
            "The first column of a table","A key with duplicate values",1,
            "Candidate keys are minimal unique identifiers; one is chosen as primary key.");
        add(l,CS,"Operating Systems","Deadlocks","Which is NOT one of the four necessary conditions for deadlock?",
            "Mutual exclusion","Hold and wait","Preemption","Circular wait",2,
            "The conditions are mutual exclusion, hold and wait, no preemption, and circular wait.");
        add(l,CS,"Operating Systems","Scheduling","Round-robin scheduling is mainly designed to improve…",
            "Throughput only","Response time for interactive users","Disk speed","Memory size",1,
            "Time quanta share the CPU so interactive tasks respond quickly.");
        add(l,CS,"Operating Systems","Memory","Virtual memory allows…",
            "Programs larger than physical RAM to run","Infinite RAM","Faster disks","No page faults",0,
            "Paging swaps pages between RAM and disk so processes can exceed physical memory.");
        add(l,CS,"Data Structures and Algorithms","Complexity","Binary search on a sorted array of n elements runs in…",
            "O(n)","O(log n)","O(n log n)","O(1)",1,"Each comparison halves the search space.");
        add(l,CS,"Data Structures and Algorithms","Trees","An inorder traversal of a binary search tree visits keys in…",
            "Random order","Descending order","Ascending order","Level order",2,
            "Left subtree, root, right subtree gives sorted order in a BST.");
        add(l,CS,"Data Structures and Algorithms","Stacks","Which application typically uses a stack?",
            "Undo feature in an editor","Print queue","Breadth-first search","Round-robin scheduling",0,
            "Undo is last-in-first-out, exactly stack behaviour.");
        add(l,CS,"Computer Networks","OSI Model","Routing decisions are made at which OSI layer?",
            "Data link","Network","Transport","Session",1,"Routers forward packets using IP addresses at the network layer.");
        add(l,CS,"Computer Networks","Protocols","TCP differs from UDP mainly because TCP provides…",
            "Lower latency","Reliable, ordered delivery","Broadcasting","Encryption by default",1,
            "TCP acknowledges and reorders segments; UDP is fire-and-forget.");
        add(l,CS,"Object Oriented Programming","Concepts","Encapsulation means…",
            "Hiding internal state behind a controlled interface","Copying code into many classes",
            "Using only static methods","Inheriting from many parents",0,
            "Private fields with public methods protect invariants.");
        add(l,CS,"Object Oriented Programming","Concepts","Polymorphism allows…",
            "One interface, many implementations","Faster compilation","Global variables","Multiple main methods",0,
            "The same method call behaves according to the object's actual type.");
        add(l,CS,"Programming Fundamentals","Basics","Which loop guarantees its body runs at least once?",
            "for","while","do-while","foreach",2,"do-while checks its condition after the first iteration.");
        add(l,CS,"Artificial Intelligence","Search","A* search is optimal when its heuristic is…",
            "Admissible (never overestimates)","Random","Always zero cost","Negative",0,
            "An admissible heuristic keeps A* optimal for tree search.");
        add(l,CS,"Machine Learning","Concepts","Overfitting means a model…",
            "Fits training data well but generalises poorly","Is too simple","Has no training data","Runs slowly",0,
            "It memorises noise instead of learning the underlying pattern.");
        add(l,CS,"Software Engineering","Process","In Scrum, a sprint is…",
            "A fixed-length iteration producing a usable increment","A bug-fixing day","A meeting","A release note",0,
            "Sprints are time-boxed iterations, typically 1-4 weeks.");
        add(l,CS,"Discrete Structures","Logic","The contrapositive of 'if P then Q' is…",
            "If Q then P","If not P then not Q","If not Q then not P","P and Q",2,
            "Contrapositive is logically equivalent to the original implication.");
        add(l,CS,"Theory of Automata","Languages","A regular language can be recognised by…",
            "A Turing machine only","A finite automaton","A pushdown automaton only","No machine",1,
            "DFAs/NFAs recognise exactly the regular languages.");
        add(l,CS,"Information Security","Cryptography","Hashing a password differs from encrypting it because hashing is…",
            "Reversible with a key","One-way","Faster to decrypt","Only for images",1,
            "Hashes cannot be reversed; verification re-hashes and compares.");
        // BBA
        add(l,BBA,"Financial Accounting I","Basics","The accounting equation is…",
            "Assets = Liabilities + Equity","Assets = Revenue - Expenses",
            "Equity = Assets + Liabilities","Liabilities = Assets + Equity",0,
            "Everything owned is financed by creditors or owners.");
        add(l,BBA,"Financial Accounting I","Basics","Depreciation is…",
            "A cash payment","Allocation of an asset's cost over its useful life",
            "A tax","A dividend",1,"It spreads cost, it is not a cash outflow each period.");
        add(l,BBA,"Principles of Marketing","Mix","The 4 Ps of marketing are…",
            "People, Process, Place, Profit","Product, Price, Place, Promotion",
            "Planning, Pricing, Packaging, Publicity","Product, People, Price, Process",1,
            "The classic marketing mix.");
        add(l,BBA,"Principles of Marketing","Segmentation","Market segmentation means…",
            "Selling to everyone","Dividing a market into groups with shared characteristics",
            "Lowering prices","Opening new branches",1,"Segments let firms target offers precisely.");
        add(l,BBA,"Principles of Management","Functions","Which is NOT a classic management function?",
            "Planning","Organizing","Leading","Speculating",3,"Planning, organizing, leading and controlling are the four functions.");
        add(l,BBA,"Microeconomics","Supply and Demand","If demand rises while supply stays constant, equilibrium price generally…",
            "Falls","Rises","Stays fixed","Becomes zero",1,"More buyers competing for the same supply bid price up.");
        add(l,BBA,"Macroeconomics","Indicators","GDP measures…",
            "Government debt","Total value of final goods and services produced in a period",
            "Exports only","Money supply",1,"GDP is the standard measure of economic output.");
        add(l,BBA,"Business Finance","Time Value","Money received today is worth more than the same amount in a year mainly because…",
            "Inflation is always zero","It can be invested and earn a return",
            "Banks require it","Prices never change",1,"Opportunity cost / earning potential creates time value.");
        add(l,BBA,"Cost Accounting","Break-even","Break-even point is where…",
            "Profit is maximum","Total revenue equals total cost","Fixed costs are zero","Sales stop",1,
            "No profit, no loss at break-even.");
        add(l,BBA,"Human Resource Management","Recruitment","Job analysis primarily produces…",
            "Pay slips","Job descriptions and specifications","Tax returns","Advertisements",1,
            "It defines duties and required qualifications for a role.");
        add(l,BBA,"Operations Management","Inventory","EOQ balances…",
            "Ordering costs against holding costs","Price against quality","Wages against rent","Tax against profit",0,
            "Economic order quantity minimises total inventory cost.");
        add(l,BBA,"Business Statistics","Averages","The median is preferred over the mean when data…",
            "Is perfectly symmetric","Contains extreme outliers","Is very small","Has no numbers",1,
            "Median resists distortion by outliers.");
        add(l,BBA,"Organizational Behavior","Motivation","In Maslow's hierarchy, the highest need is…",
            "Safety","Esteem","Self-actualization","Physiological",2,
            "Self-actualization sits at the top of the pyramid.");
        add(l,BBA,"Corporate Finance","Risk","Diversification reduces…",
            "All risk","Unsystematic (firm-specific) risk","Market risk to zero","Interest rates",1,
            "Firm-specific risk can be diversified away; market risk cannot.");
        add(l,BBA,"Entrepreneurship","Basics","A minimum viable product (MVP) is…",
            "The final polished product","The smallest version that tests the core idea with real users",
            "A loan application","A marketing slogan",1,"MVPs validate assumptions cheaply before building more.");
        add(l,BBA,"Business Law","Contracts","A valid contract generally requires…",
            "Offer, acceptance, consideration and intention","Only a handshake","A witness always","Government approval",0,
            "These elements make an agreement legally enforceable.");
        add(l,BBA,"Supply Chain Management","Logistics","Just-in-time (JIT) aims to…",
            "Stockpile inventory","Receive materials only as needed, minimising inventory",
            "Delay production","Avoid suppliers",1,"JIT cuts holding costs but needs reliable suppliers.");
        add(l,BBA,"Strategic Management","Analysis","SWOT analysis examines…",
            "Strengths, Weaknesses, Opportunities, Threats","Sales, Wages, Output, Tax",
            "Systems, Work, Orders, Teams","Shares, Wealth, Options, Trade",0,
            "Internal strengths/weaknesses, external opportunities/threats.");
        add(l,BBA,"Digital Marketing","Metrics","Click-through rate (CTR) is…",
            "Clicks divided by impressions","Sales divided by clicks","Impressions divided by clicks","Cost per click",0,
            "CTR shows how often viewers clicked an ad or link.");
        add(l,BBA,"Investment Analysis","Returns","If an investment grows from 100 to 115 in a year, its return is…",
            "115%","15%","1.5%","85%",1,"(115-100)/100 = 15%.");
        return l;
    }
}
