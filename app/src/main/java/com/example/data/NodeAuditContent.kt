package com.example.data

object NodeAuditContent {

  val pilotContextSummaryBn =
    "Craftly Robot (cloud.craftlyrobot.com)-এর মতো P2P ডিস্ট্রিবিউটেড এআই কম্পিউট নেটওয়ার্কে সাধারণ পিসি বা ল্যাপটপ যুক্ত করার আগে কারিগরি দুর্বলতা ও ব্যক্তিগত ঝুঁকি যাচাইয়ের জন্য এই বিশ্লেষণী টুলটি তৈরি করা হয়েছে।"

  val vulnerabilities: List<VulnerabilitySpec> =
    listOf(
      VulnerabilitySpec(
        id = "memory_bandwidth",
        titleBn = "মেমরি ব্যান্ডউইথ ও বটলনেক",
        shortTitleBn = "মেমরি বটলনেক",
        englishTag = "HBM vs DDR4/DDR5",
        severity = RiskSeverity.CRITICAL,
        summaryBn = "ডেটা সেন্টার GPU-এর HBM ব্যান্ডউইথ ১–৩ TB/s, আর সাধারণ পিসির DDR4/DDR5 মাত্র ৫০–১০০ GB/s।",
        deepDiveBn =
          "আধুনিক ডেটা সেন্টারের জিপিইউগুলোতে HBM (High Bandwidth Memory) ব্যবহার করা হয়, যার ব্যান্ডউইথ প্রতি সেকেন্ডে ১ থেকে ৩ টেরাবাইট (TB/s)। পক্ষান্তরে, সাধারণ পিসির সিস্টেম RAM (DDR4 বা DDR5)-এর ব্যান্ডউইথ মাত্র ৫০ থেকে ১০০ জিবি/সেকেন্ড। যখন মডেলের বিভিন্ন লেয়ার ইন্টারনেটের মাধ্যমে এক পিসি থেকে অন্য পিসিতে আদান-প্রদান হয়, তখন নেটওয়ার্ক স্পিড ও ধীরগতির RAM-এর কারণে ইনফারেন্স স্পিড (Token generation speed) মারাত্মকভাবে কমে যায়, যা রিয়েল-টাইম ব্যবহারের জন্য অনুপযোগী হতে পারে।",
        metricHighlight = "~20–30x",
        metricLabelBn = "ব্যান্ডউইথ ঘাটতি",
        mitigationPointsBn =
          listOf(
            "মডেল কোয়ান্টাইজেশন (4-bit / 8-bit) মেমরি ট্রান্সফার কিছুটা কমাতে সাহায্য করে।",
            "একই লো-লেটেন্সি লোকাল ক্লস্টার ছাড়া রিয়েল-টাইম টোকেন জেনারেশন কঠিন।",
          ),
      ),
      VulnerabilitySpec(
        id = "straggler_pipeline",
        titleBn = "লেয়ার পাইপলাইনিং ও 'Straggler' সমস্যা",
        shortTitleBn = "Straggler স্টল",
        englishTag = "Sequential Pipeline",
        severity = RiskSeverity.HIGH,
        summaryBn = "মাঝপথের একটি ধীর নোডের কারণে পুরো সিকোয়েনশিয়াল ইনফারেন্স পাইপলাইন আটকে যেতে পারে।",
        deepDiveBn =
          "ডিস্ট্রিবিউটেড ইনফারেন্সে মডেলের লেয়ারগুলো ক্রমানুসারে (Sequential pipeline) কাজ করে। লেয়ার ১ প্রসেস করে লেয়ার ২-এর কাছে ডেটা পাঠাতে হয়। মাঝপথে যদি কোনো একটি নোডের ইন্টারনেট ল্যাগ করে বা সিপিইউ স্লো হয়ে যায়, তবে পুরো পাইপলাইনটি ব্লক বা 'Stall' হয়ে যায়। একে ডিস্ট্রিবিউটেড সিস্টেমে Straggler Problem বলা হয়।",
        metricHighlight = "1 নোড",
        metricLabelBn = "পুরো জব ব্লক করে",
        mitigationPointsBn =
          listOf(
            "রিডান্ড্যান্ট ব্যাকআপ নোড ও ডাইনামিক রাউটিং না থাকলে ল্যাগ এড়ানো সম্ভব নয়।",
            "সিমুলেটরে Straggler নোড চালু করে পাইপলাইনের বিলম্ব সরাসরি দেখুন।",
          ),
      ),
      VulnerabilitySpec(
        id = "fault_tolerance",
        titleBn = "ফল্ট টলারেন্স ও ড্রপআউট ম্যানেজমেন্ট",
        shortTitleBn = "নোড ড্রপআউট",
        englishTag = "Fault Tolerance",
        severity = RiskSeverity.HIGH,
        summaryBn = "আবাসিক Wi-Fi বিচ্ছিন্ন বা পিসি স্লিপ হলে চলমান এআই জব ব্যর্থ হয়ে নতুন করে শুরু করতে হয়।",
        deepDiveBn =
          "আবাসিক ওয়াইফাই বা সাধারণ ইউজারদের কম্পিউটার যেকোনো সময় রিস্টার্ট হতে পারে, স্লিপ মোডে চলে যেতে পারে বা সংযোগ বিচ্ছিন্ন হতে পারে। একটি বড় এআই প্রম্পট প্রসেস হওয়ার মাঝপথে যদি কোনো নোড ড্রপ আউট করে, তবে পুরো জবটি ফেইল করবে এবং অরকেস্ট্রেটরকে আবার নতুন করে শুরু করতে হবে।",
        metricHighlight = "Restart",
        metricLabelBn = "মাঝপথে ব্যর্থতার ঝুঁকি",
        mitigationPointsBn =
          listOf(
            "চেকপয়েন্ট রিকভারি বা DHT-ভিত্তিক বিকল্প রাউটিং ছাড়া জব সম্পূর্ণতা অনিশ্চিত।",
            "পাইলট ক্লায়েন্টের ক্ষেত্রে অপ্রত্যাশিত ডিসকানেক্টে পেনাল্টি আছে কি না জেনে নিন।",
          ),
      ),
      VulnerabilitySpec(
        id = "data_privacy",
        titleBn = "ডেটা প্রাইভেসি ও সিকিউরিটি রিস্ক",
        shortTitleBn = "প্রাইভেসি ঝুঁকি",
        englishTag = "Activation Exposure",
        severity = RiskSeverity.CRITICAL,
        summaryBn = "দুর্বল সিকিউরিটি বা ম্যালওয়্যারযুক্ত নোডে প্রম্পট/ইন্টারমিডিয়েট অ্যাক্টিভেশন প্রসেস হলে ডেটা ফাঁসের ঝুঁকি।",
        deepDiveBn =
          "ইউজার যখন কোনো প্রম্পট বা ডেটা পাঠান, আর সেই ডেটা বা ইন্টারমিডিয়েট অ্যাক্টিভেশন (Intermediate Activations) যদি এমন কোনো ইউজারের মেশিনে প্রসেস হয় যার নিজস্ব সিকিউরিটি দুর্বল বা সিস্টেমে ম্যালওয়্যার আছে, তবে ডেটা হ্যাকিং, রিভার্স-ইঞ্জিনিয়ারিং বা প্রাইভেসি লঙ্ঘনের বড় ঝুঁকি থাকে।",
        metricHighlight = "TEE নেই",
        metricLabelBn = "সাধারণ পিসিতে সীমাবদ্ধতা",
        mitigationPointsBn =
          listOf(
            "সংবেদনশীল, ব্যক্তিগত বা ব্যবসায়িক ডেটা কখনোই অবিশ্বস্ত P2P নেটওয়ার্কে পাঠাবেন না।",
            "ক্লায়েন্ট অ্যাপটি কনটেইনার বা স্যান্ডবক্সে চলে কি না অবশ্যই যাচাই করুন।",
          ),
      ),
    )

  val checklistCategories: List<ChecklistCategory> =
    listOf(
      ChecklistCategory(
        id = "resource_thermal",
        indexNumber = 1,
        titleBn = "রিসোর্স কন্ট্রোল ও থার্মাল মনিটরিং",
        englishTag = "Resource Capping",
        items =
          listOf(
            ChecklistItem(
              id = "rt_1",
              categoryId = "resource_thermal",
              questionBn = "সর্বোচ্চ RAM বা CPU/GPU ব্যবহারের সীমা নির্ধারণের সুবিধা আছে কি?",
              guidanceBn = "সিস্টেম যেন পুরোপুরি লক বা স্লো না হয়, সেজন্য হার্ডওয়্যার ক্যাপ থাকা জরুরি।",
              severityWeight = 12,
            ),
            ChecklistItem(
              id = "rt_2",
              categoryId = "resource_thermal",
              questionBn = "একটানা ফুল লোডে থার্মাল থ্রটল বা অতিরিক্ত গরম হওয়া দেখার মনিটরিং টুল আছে কি?",
              guidanceBn = "দীর্ঘমেয়াদি অতিরিক্ত তাপমাত্রা ল্যাপটপ বা ডেস্কটপের যন্ত্রাংশের আয়ু কমিয়ে দেয়।",
              severityWeight = 10,
            ),
          ),
      ),
      ChecklistCategory(
        id = "electricity_cost",
        indexNumber = 2,
        titleBn = "ইলেকট্রিক বিল বনাম অর্থনৈতিক লাভ",
        englishTag = "Cost-Benefit Analysis",
        items =
          listOf(
            ChecklistItem(
              id = "ec_1",
              categoryId = "electricity_cost",
              questionBn = "পাইলট ফেজে পেমেন্টের শর্ত কি লিখিত ও নিশ্চিত (নাকি কেবল ভবিষ্যৎ প্রতিশ্রুতি)?",
              guidanceBn = "নিশ্চিত পেমেন্ট কাঠামো ছাড়া বিদ্যুৎ খরচ পকেট থেকে যাবে।",
              severityWeight = 12,
            ),
            ChecklistItem(
              id = "ec_2",
              categoryId = "electricity_cost",
              questionBn = "ক্যালকুলেটর দিয়ে মাসিক বিদ্যুৎ বিল ও সম্ভাব্য আয়ের তুলনা করেছেন কি?",
              guidanceBn = "কমপক্ষে ব্রেক-ইভেন পয়েন্ট (লাভ ≥ বিদ্যুৎ বিল) হিসাব করে সিদ্ধান্ত নিন।",
              severityWeight = 8,
            ),
          ),
      ),
      ChecklistCategory(
        id = "sandbox_isolation",
        indexNumber = 3,
        titleBn = "স্যান্ডবক্স ও সিস্টেম আইসোলেশন",
        englishTag = "Sandbox Isolation",
        items =
          listOf(
            ChecklistItem(
              id = "si_1",
              categoryId = "sandbox_isolation",
              questionBn = "ক্লায়েন্ট অ্যাপ্লিকেশনটি কি নিরাপদ স্যান্ডবক্স বা কনটেইনারে রান করছে?",
              guidanceBn = "Docker/VM বা শক্তিশালী স্যান্ডবক্স ছাড়া হোস্ট OS সরাসরি ঝুঁকিতে থাকে।",
              severityWeight = 14,
            ),
            ChecklistItem(
              id = "si_2",
              categoryId = "sandbox_isolation",
              questionBn = "লোকাল ফাইল সিস্টেম, ব্রাউজার ডাটা ও সংবেদনশীল ফোল্ডারে প্রবেশাধিকার বন্ধ আছে কি?",
              guidanceBn = "ন্যূনতম পারমিশন (Least Privilege) নীতি মেনে ফাইল অ্যাক্সেস যাচাই করুন।",
              severityWeight = 12,
            ),
          ),
      ),
      ChecklistCategory(
        id = "network_firewall",
        indexNumber = 4,
        titleBn = "নেটওয়ার্ক এবং ফায়ারওয়াল ঝুঁকি",
        englishTag = "Network & Ports",
        items =
          listOf(
            ChecklistItem(
              id = "nf_1",
              categoryId = "network_firewall",
              questionBn = "রাউটার বা ফায়ারওয়ালে কোনো ইনকামিং পোর্ট ওপেন / Port Forwarding লাগছে কি?",
              guidanceBn = "ওপেন পোর্ট হ্যাকারদের জন্য আপনার লোকাল নেটওয়ার্কে প্রবেশের পথ তৈরি করতে পারে।",
              severityWeight = 12,
            ),
            ChecklistItem(
              id = "nf_2",
              categoryId = "network_firewall",
              questionBn = "আবাসিক নেটওয়ার্ক আইসোলেশন (যেমন গেস্ট নেটওয়ার্ক বা VLAN) বিবেচনা করেছেন কি?",
              guidanceBn = "একই Wi-Fi-এর অন্য ব্যক্তিগত ডিভাইস থেকে নোডটি আলাদা রাখা নিরাপদ।",
              severityWeight = 8,
            ),
          ),
      ),
      ChecklistCategory(
        id = "tos_privacy",
        indexNumber = 5,
        titleBn = "পরিষ্কার টার্মস ও প্রাইভেসি পলিসি",
        englishTag = "TOS & Privacy",
        items =
          listOf(
            ChecklistItem(
              id = "tp_1",
              categoryId = "tos_privacy",
              questionBn = "লোকাল ডিভাইস বা ডেটা কীভাবে ব্যবহৃত হবে তা প্রাইভেসি পলিসিতে স্পষ্ট কি?",
              guidanceBn = "অস্পষ্ট নীতি বা টেলিমেট্রি সংগ্রহে সতর্ক থাকুন।",
              severityWeight = 6,
            ),
            ChecklistItem(
              id = "tp_2",
              categoryId = "tos_privacy",
              questionBn = "হার্ডওয়্যার ক্ষতি বা নিরাপত্তা সমস্যার ক্ষেত্রে কোম্পানির দায়বদ্ধতা উল্লেখ আছে কি?",
              guidanceBn = "পাইলট চুক্তিতে দায়বদ্ধতা সীমিত থাকলে সেই ঝুঁকি সম্পূর্ণ আপনার ওপর বর্তাবে।",
              severityWeight = 6,
            ),
          ),
      ),
    )

  val allChecklistItems: List<ChecklistItem> = checklistCategories.flatMap { it.items }

  val openSourceAlternatives: List<OpenSourceAlternative> =
    listOf(
      OpenSourceAlternative(
        name = "Petals",
        taglineBn = "BitTorrent-স্টাইল ডিস্ট্রিবিউটেড LLM ইনফারেন্স ও ফাইন-টিউনিং",
        licenseOrType = "Open Source (MIT)",
        strengthsBn =
          listOf(
            "কোডবেস সম্পূর্ণ ওপেন-সোর্স — নিরাপত্তা অডিট করা সম্ভব",
            "স্বেচ্ছাসেবী GPU নোডের মধ্যে লেয়ার ভাগ করে বড় মডেল চালানো যায়",
            "কোনো নোড ড্রপ করলে অটো-রিকভারি ও ব্যাকআপ রাউটিং সমর্থন করে",
          ),
        limitationsBn =
          listOf(
            "পাবলিক সোয়ার্মে ডেটা প্রাইভেসির সীমাবদ্ধতা থেকেই যায়",
            "ইন্টারনেট লেটেন্সির কারণে ডেডিকেটেড GPU-এর চেয়ে ধীর",
          ),
      ),
      OpenSourceAlternative(
        name = "Hivemind",
        taglineBn = "DHT-ভিত্তিক ডিসেন্ট্রালাইজড ডিপ লার্নিং লাইব্রেরি",
        licenseOrType = "Open Source (MIT)",
        strengthsBn =
          listOf(
            "কেন্দ্রীয় অরকেস্ট্রেটর ছাড়াই পিয়ার ডিসকভারি ও ফল্ট টলারেন্স",
            "Petals-এর মূল নেটওয়ার্কিং ও ডিস্ট্রিবিউটেড কোঅর্ডিনেশন লেয়ার",
            "গবেষণামূলক ও কাস্টম প্রাইভেট ক্লাস্টারের জন্য অত্যন্ত উপযোগী",
          ),
        limitationsBn =
          listOf(
            "সাধারণ ইউজারদের জন্য সেটআপ ও রক্ষণাবেক্ষণ তুলনামূলক জটিল",
            "হোম হার্ডওয়্যারের মেমরি ব্যান্ডউইথ সীমা দূর করতে পারে না",
          ),
      ),
    )
}
