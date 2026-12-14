
package com.stiv.englishreplyassistant;
import java.util.*;
public class Suggestions {
    public static class Reply { public final String en, bn; Reply(String e,String b){en=e;bn=b;} }
    static final Map<String,String> SLANG=new LinkedHashMap<>();
    static {
        SLANG.put("lol","laugh out loud = khub hashi pacche");
        SLANG.put("iykyk","if you know you know = jara jane tarai bujhbe");
        SLANG.put("btw","by the way = kotha prosonge");
        SLANG.put("wyd","what are you doing = tumi ki korcho");
        SLANG.put("rn","right now = ekhoni");
        SLANG.put("idk","I don't know = ami jani na");
        SLANG.put("imo","in my opinion = amar mote");
        SLANG.put("tbh","to be honest = sotti bolte");
        SLANG.put("omg","oh my god = hay Allah / obak kando");
        SLANG.put("brb","be right back = ekhoni aschi");
        SLANG.put("asap","as soon as possible = jotota taratari sombhob");
        SLANG.put("pls","please = doya kore");
        SLANG.put("thx","thanks = dhonnobad");
        SLANG.put("u","you = tumi");
        SLANG.put("ur","your = tomar");
        SLANG.put("gonna","going to = korte jacchi");
        SLANG.put("wanna","want to = korte chai");
        SLANG.put("gotta","have to = kortei hobe");
        SLANG.put("fr","for real = sotti sotti");
        SLANG.put("ngl","not gonna lie = mittha bolbo na");
        SLANG.put("smh","shaking my head = birokto / hotash");
        SLANG.put("fyi","for your information = tomar janar jonno");
    }
    public static String explain(String msg){
        String low=" "+msg.toLowerCase(Locale.US).replaceAll("[^a-z ]"," ")+" ";
        StringBuilder sb=new StringBuilder();
        for(Map.Entry<String,String> e:SLANG.entrySet()){
            if(low.contains(" "+e.getKey()+" ")) sb.append(e.getKey()).append(" = ").append(e.getValue()).append("\n");
        }
        if(low.contains(" how are you ")) sb.append("Mane: Tumi kemon acho?\n");
        else if(low.contains(" where are you ")) sb.append("Mane: Tumi kothay acho?\n");
        else if(low.contains(" what are you doing ")||low.contains(" wyd ")) sb.append("Mane: Tumi ki korcho?\n");
        else if(low.contains(" thank ")) sb.append("Mane: Se tomake dhonnobad dicche.\n");
        else if(low.contains(" sorry ")) sb.append("Mane: Se dukkhito bolche / maf chaiche.\n");
        else if(low.contains(" call me ")) sb.append("Mane: Amake call dao.\n");
        else if(low.contains(" how much ")) sb.append("Mane: Dam koto?\n");
        if(sb.length()==0) sb.append("Ei message tar full mane app e paste kore dekhe nite paro. Niche manan soi reply deya ache.\n");
        return sb.toString().trim();
    }
    public static List<Reply> forMessage(String msg){
        String m=msg.toLowerCase(Locale.US);
        List<Reply> r=new ArrayList<>();
        if(m.contains("how are you")||m.contains("how r u")||m.contains("hru")){
            r.add(new Reply("I'm fine, thank you. How about you?","Ami bhalo achi, dhonnobad. Tumi kemon acho?"));
            r.add(new Reply("I'm good! What about you?","Ami bhalo! Tomar ki khobor?"));
            r.add(new Reply("Alhamdulillah, I'm fine.","Alhamdulillah, ami bhalo achi."));
        } else if(m.contains("wyd")||m.contains("what are you doing")||m.contains("what r u doing")){
            r.add(new Reply("Nothing much, just chilling. You?","Temon kichu na, boshe achi. Tumi?"));
            r.add(new Reply("I'm a bit busy right now. I'll text you later.","Ami ekhon ektu busy achi. Pore msg dibo."));
            r.add(new Reply("Just relaxing at home.","Bashay rest nicchi."));
        } else if(m.contains("where are you")||m.contains("where r u")){
            r.add(new Reply("I'm at home right now.","Ami ekhon bashay achi."));
            r.add(new Reply("I'm outside. I'll be back soon.","Ami baire achi. Shighroi fire ashbo."));
            r.add(new Reply("Why? Is everything okay?","Keno? Shob thik ache to?"));
        } else if(m.contains("lol")||m.contains("haha")||m.contains("funny")){
            r.add(new Reply("lol yeah, that was so funny","Ha ha, oita khub mojar chilo"));
            r.add(new Reply("I know right! 😂","Tai na bolo! 😂"));
            r.add(new Reply("You always make me laugh","Tumi shob somoy amake hashao"));
        } else if(m.contains("thank")){
            r.add(new Reply("You're welcome!","Shagotom / kono bepar na!"));
            r.add(new Reply("Anytime!","Jekono somoy!"));
            r.add(new Reply("No problem at all.","Kono somossa nai."));
        } else if(m.contains("sorry")){
            r.add(new Reply("It's okay, no problem.","Thik ache, kono somossa nai."));
            r.add(new Reply("Don't worry about it.","Eta niye chinta koro na."));
            r.add(new Reply("It's fine, really.","Sottii thik ache."));
        } else if(m.contains("call")){
            r.add(new Reply("Okay, I'll call you in a bit.","Thik ache, ami ektu pore call dicchi."));
            r.add(new Reply("Sorry, I can't talk right now. Let's chat here.","Dukkhito, ekhon kotha bolte parbo na. Ekhanei chat kori."));
            r.add(new Reply("Sure, give me a minute.","Obosshoi, amake ek minute dao."));
        } else if(m.contains("how much")||m.contains("price")){
            r.add(new Reply("Let me check and tell you.","Ami dekhe janacchi."));
            r.add(new Reply("I'll send you the price shortly.","Ami shighroi dam ta pathiye dicchi."));
        } else if(m.contains("meet")||m.contains("come")){
            r.add(new Reply("Okay, when and where?","Thik ache, kokhon ar kothay?"));
            r.add(new Reply("Sorry, I can't today. Maybe tomorrow?","Dukkhito, aj parbo na. Kal hobe?"));
            r.add(new Reply("Sure, I'll be there.","Obosshoi, ami ashbo."));
        } else if(m.trim().endsWith("?")){
            r.add(new Reply("Yes, sure.","Ha, obosshoi."));
            r.add(new Reply("Sorry, I can't right now.","Dukkhito, ekhon parbo na."));
            r.add(new Reply("Let me think and tell you.","Ami bhebe janacchi."));
            r.add(new Reply("Can you explain a bit more?","Tumi ki ektu bujhiye bolba?"));
        } else if(m.contains("hi")||m.contains("hello")||m.contains("hey")||m.contains("assalamu")){
            r.add(new Reply("Hi! How are you?","Hi! Tumi kemon acho?"));
            r.add(new Reply("Hello! Nice to hear from you.","Hello! Tomar msg peye bhalo laglo."));
            r.add(new Reply("Hey! What's up?","Hey! Ki khobor?"));
        } else {
            r.add(new Reply("Okay, I understand.","Thik ache, ami bujhlam."));
            r.add(new Reply("Sounds good!","Bhalo shonacche!"));
            r.add(new Reply("Really? Tell me more.","Sotti? Aro bolo."));
            r.add(new Reply("Sorry, I didn't understand. Can you say it simply?","Dukkhito, bujhlam na. Sohoj kore bolba?"));
        }
        r.add(new Reply("Give me a moment, I'll reply properly.","Amake ektu somoy dao, thik moto reply dicchi."));
        return r;
    }
}
