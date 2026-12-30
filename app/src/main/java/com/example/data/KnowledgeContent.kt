package com.example.data

data class GlossaryTerm(
  val id: String,
  val termEn: String,
  val titleBn: String,
  val categoryBn: String,
  val definitionBn: String,
)

data class HardeningStep(
  val id: String,
  val indexNumber: Int,
  val titleBn: String,
  val categoryEn: String,
  val summaryBn: String,
  val commandSnippet: String? = null,
  val warningBn: String? = null,
)

object KnowledgeContent {

  val glossaryCategories = listOf("সব", "হার্ডওয়্যার", "নেটওয়ার্ক", "নিরাপত্তা", "অর্থনীতি")

  val glossaryTerms: List<GlossaryTerm> =
    listOf(
      GlossaryTerm(
        id = "hbm",
        termEn = "HBM (High Bandwidth Memory)",
        titleBn = "উচ্চ ব্যান্ডউইথ মেমরি",
        categoryBn = "হার্ডওয়্যার",
        definitionBn =
          "ডেটা সেন্টার GPU-তে ব্যবহৃত স্ট্যাকড মেমরি যার গতি ১–৩ TB/s। সাধারণ পিসির DDR4/DDR5 RAM-এর চেয়ে ২০–৩০ গুণ দ্রুত, ফলে বড় LLM ইনফারেন্স অনেক মসৃণ হয়।",
      ),
      GlossaryTerm(
        id = "ddr5",
        termEn = "DDR4 / DDR5 RAM",
        titleBn = "সাধারণ সিস্টেম মেমরি",
        categoryBn = "হার্ডওয়্যার",
        definitionBn =
          "হোম পিসি বা ল্যাপটপের মেমরি যার ব্যান্ডউইথ সাধারণত ৫০–১০০ GB/s। P2P নেটওয়ার্কে বড় মডেলের লেয়ার এখানে রাখলে টোকেন তৈরির গতি ধীর হয়ে যায়।",
      ),
      GlossaryTerm(
        id = "quantization",
        termEn = "Quantization (4-bit / 8-bit)",
        titleBn = "মডেল সংকোচন কৌশল",
        categoryBn = "হার্ডওয়্যার",
        definitionBn =
          "মডেলের ওয়েটগুলো FP16/BF16 থেকে ৪-বিট বা ৮-বিটে নামিয়ে আনার প্রক্রিয়া। এতে মেমরি ও ব্যান্ডউইথ খরচ কমে, তবে সূক্ষ্ম মানে সামান্য প্রভাব পড়তে পারে।",
      ),
      GlossaryTerm(
        id = "straggler",
        termEn = "Straggler Problem",
        titleBn = "ধীর নোডজনিত জট",
        categoryBn = "নেটওয়ার্ক",
        definitionBn =
          "সিকোয়েনশিয়াল পাইপলাইনে কোনো একটি নোড ধীর বা ল্যাগি হলে পুরো ইনফারেন্স জব আটকে পড়ে। ডিস্ট্রিবিউটেড সিস্টেমে এটি সবচেয়ে বড় পারফরম্যান্স ঝুঁকি।",
      ),
      GlossaryTerm(
        id = "jitter",
        termEn = "Jitter (RTT Variation)",
        titleBn = "লেটেন্সির ওঠানামা",
        categoryBn = "নেটওয়ার্ক",
        definitionBn =
          "পরপর পাঠানো প্যাকেটের লেটেন্সির পার্থক্য। গড় পিং কম হলেও জিটার বেশি হলে রিয়েল-টাইম AI রেসপন্স থেমে থেমে আসে ও স্ট্র্যাগলার ঝুঁকি বাড়ে।",
      ),
      GlossaryTerm(
        id = "dht",
        termEn = "DHT (Distributed Hash Table)",
        titleBn = "বিকেন্দ্রীকৃত নোড সূচি",
        categoryBn = "নেটওয়ার্ক",
        definitionBn =
          "কেন্দ্রীয় সার্ভার ছাড়াই কোন নোডের কাছে কোন মডেল লেয়ার আছে তা খুঁজে বের করার পিয়ার-টু-পিয়ার প্রোটোকল (যেমন Hivemind ও Petals ব্যবহার করে)।",
      ),
      GlossaryTerm(
        id = "failover",
        termEn = "Backup Failover / Redundancy",
        titleBn = "স্বয়ংক্রিয় বিকল্প নোড",
        categoryBn = "নেটওয়ার্ক",
        definitionBn =
          "একটি নোড হঠাৎ বিচ্ছিন্ন হলে জব পুরোপুরি রিস্টার্ট না করে একই লেয়ারের ব্যাকআপ নোডে পাঠিয়ে দেওয়ার সুরক্ষা ব্যবস্থা।",
      ),
      GlossaryTerm(
        id = "tee",
        termEn = "TEE (Trusted Execution Environment)",
        titleBn = "নিরাপদ এনক্লেভ",
        categoryBn = "নিরাপত্তা",
        definitionBn =
          "হার্ডওয়্যার-ভিত্তিক আইসোলেটেড মেমরি অঞ্চল যা হোস্ট OS থেকেও ডেটা লুকিয়ে রাখে। সাধারণ আবাসিক পিসিতে এ ধরনের সুরক্ষা থাকে না।",
      ),
      GlossaryTerm(
        id = "activation_exposure",
        termEn = "Intermediate Activations",
        titleBn = "মধ্যবর্তী মডেল ডেটা",
        categoryBn = "নিরাপত্তা",
        definitionBn =
          "প্রম্পট প্রসেসের সময় এক নোড থেকে আরেক নোডে পাঠানো টেনসর ডেটা। দুর্বল বা ম্যালওয়্যারযুক্ত নোডে এগুলো রিভার্স-ইঞ্জিনিয়ারিং বা ফাঁস হতে পারে।",
      ),
      GlossaryTerm(
        id = "sandbox",
        termEn = "Sandbox / Container",
        titleBn = "আলাদা নিরাপদ পরিবেশ",
        categoryBn = "নিরাপত্তা",
        definitionBn =
          "Docker বা VM-এর মতো সীমাবদ্ধ পরিবেশ যাতে পাইলট ক্লায়েন্ট আপনার ব্যক্তিগত ফাইল, ব্রাউজার পাসওয়ার্ড বা মূল OS-এ প্রবেশ করতে না পারে।",
      ),
      GlossaryTerm(
        id = "vlan",
        termEn = "VLAN / Guest Network",
        titleBn = "নেটওয়ার্ক আইসোলেশন",
        categoryBn = "নিরাপত্তা",
        definitionBn =
          "রাউটারে আলাদা গেস্ট Wi-Fi বা VLAN তৈরি করে কম্পিউট নোডকে আপনার ফোন, ব্যাংকিং ডিভাইস ও ব্যক্তিগত ল্যাপটপ থেকে বিচ্ছিন্ন রাখা।",
      ),
      GlossaryTerm(
        id = "breakeven",
        termEn = "Break-Even Point",
        titleBn = "লাভ-ক্ষতি সমতা বিন্দু",
        categoryBn = "অর্থনীতি",
        definitionBn =
          "মাসে ন্যূনতম যে আয় হলে বিদ্যুৎ বিল ও হার্ডওয়্যার ক্ষয়ের খরচ পুরোপুরি উঠে আসে এবং নিট লাভ শূন্য হয়।",
      ),
      GlossaryTerm(
        id = "depreciation",
        termEn = "Hardware Depreciation",
        titleBn = "যন্ত্রাংশের মাসিক ক্ষয়",
        categoryBn = "অর্থনীতি",
        definitionBn =
          "একটানা ফুল লোডে চললে ব্যাটারি, ফ্যান, SSD ও GPU-এর আয়ু কমে যায়। প্রকৃত লাভ বুঝতে বিদ্যুৎ বিলের সাথে এই ক্ষয় যোগ করা জরুরি।",
      ),
    )

  val hardeningSteps: List<HardeningStep> =
    listOf(
      HardeningStep(
        id = "docker_limits",
        indexNumber = 1,
        titleBn = "Docker কনটেইনারে CPU, RAM ও ফাইল সীমা নির্ধারণ",
        categoryEn = "Docker Isolation",
        summaryBn =
          "ক্লায়েন্ট অ্যাপ কখনোই সরাসরি হোস্ট OS-এ চালাবেন না। Read-only রুট, সীমিত মেমরি এবং নো-প্রিভিলেজ মোডে কনটেইনার রান করুন।",
        commandSnippet =
          "docker run --rm --read-only --cap-drop=ALL \\\n  --security-opt no-new-privileges \\\n  --cpus=\"2.0\" --memory=\"4g\" \\\n  --pids-limit=128 node-client:latest",
        warningBn = "কখনোই `--privileged` বা হোস্টের `/home` ফোল্ডার মাউন্ট করবেন না।",
      ),
      HardeningStep(
        id = "vlan_isolation",
        indexNumber = 2,
        titleBn = "রাউটারে Guest Wi-Fi / VLAN দিয়ে আলাদা করুন",
        categoryEn = "Network Segmentation",
        summaryBn =
          "P2P নোডকে আলাদা সাবনেট বা Guest Network-এ রাখুন যাতে কোনো আক্রমণ হলে সেটি আপনার ব্যক্তিগত ফোন বা LAN ফাইল শেয়ারে পৌঁছাতে না পারে।",
        warningBn = "রাউটারে UPnP বন্ধ রাখুন এবং অপ্রয়োজনীয় Port Forwarding খুলবেন না।",
      ),
      HardeningStep(
        id = "firewall_egress",
        indexNumber = 3,
        titleBn = "ফায়ারওয়ালে ইনকামিং পোর্ট বন্ধ ও আউটগোয়িং লগ পর্যবেক্ষণ",
        categoryEn = "Firewall Rules",
        summaryBn =
          "শুধু প্রয়োজনীয় HTTPS (443) বা নির্দিষ্ট P2P পোর্ট ছাড়া বাকি সব ইনকামিং ট্রাফিক ব্লক করুন এবং অস্বাভাবিক ডেটা আপলোড নজরদারি করুন।",
        commandSnippet =
          "sudo ufw default deny incoming\nsudo ufw default allow outgoing\nsudo ufw enable",
      ),
      HardeningStep(
        id = "thermal_cap",
        indexNumber = 4,
        titleBn = "তাপমাত্রা মনিটরিং ও পাওয়ার লিমিট সেট করুন",
        categoryEn = "Thermal Protection",
        summaryBn =
          "ল্যাপটপে একটানা ৮০°C+-এ চালাবেন না। CPU/GPU পাওয়ার লিমিট সেট করুন এবং স্বয়ংক্রিয় তাপমাত্রা সতর্কতা চালু রাখুন।",
        commandSnippet = "sensors   # Linux-এ CPU/GPU তাপমাত্রা দেখার জন্য",
        warningBn = "ল্যাপটপের ভেন্ট বন্ধ অবস্থায় বা চার্জারের ব্যাটারি ৮০%+ ফুল লক করে দীর্ঘক্ষণ লোড দেবেন না।",
      ),
      HardeningStep(
        id = "dedicated_account",
        indexNumber = 5,
        titleBn = "আলাদা ইমেইল ও সীমিত ইউজার অ্যাকাউন্ট ব্যবহার করুন",
        categoryEn = "Least Privilege",
        summaryBn =
          "মূল প্রশাসনিক (Admin) অ্যাকাউন্টের বদলে আলাদা স্ট্যান্ডার্ড ইউজার এবং পাইলট নেটওয়ার্কের জন্য স্বতন্ত্র ইমেইল/পাসওয়ার্ড ব্যবহার করুন।",
      ),
    )
}
