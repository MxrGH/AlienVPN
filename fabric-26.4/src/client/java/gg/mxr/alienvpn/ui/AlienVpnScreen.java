package gg.mxr.alienvpn.ui;

import gg.mxr.alienvpn.AlienVpnConfig;
import gg.mxr.alienvpn.net.ServerDirectory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class AlienVpnScreen extends Screen {
    private List<ServerDirectory.Server> servers=List.of();
    private String status="Loading Germany server directories...";
    private String selected="No server selected";
    private boolean loading=true;

    public AlienVpnScreen(){super(Component.literal("AlienVPN"));}

    @Override protected void init(){
        int center=this.width/2, buttonWidth=Math.min(260,this.width-40), left=center-buttonWidth/2;
        addRenderableWidget(new RoundedButton(left,this.height/2+24,buttonWidth,22,Component.literal("Refresh servers"),b->refresh()));
        addRenderableWidget(new RoundedButton(left,this.height/2+51,buttonWidth,22,Component.literal("Choose random Germany server"),b->chooseRandom()));
        addRenderableWidget(new RoundedButton(left,this.height/2+78,buttonWidth,22,Component.literal("Connect"),b->connect()));
        addRenderableWidget(new RoundedButton(left,this.height/2+111,buttonWidth,22,Component.literal("Done"),b->onClose()));
        int sw=108,gap=8,sl=center-(sw*3+gap*2)/2;
        addRenderableWidget(new RoundedButton(sl,this.height/2+140,sw,22,Component.literal("Accent: "+(AlienVpnConfig.accentIndex()+1)),b->{AlienVpnConfig.cycleAccent();b.setMessage(Component.literal("Accent: "+(AlienVpnConfig.accentIndex()+1)));}));
        addRenderableWidget(new RoundedButton(sl+sw+gap,this.height/2+140,sw,22,Component.literal(AlienVpnConfig.isLightMode()?"Theme: Light":"Theme: Dark"),b->{AlienVpnConfig.toggleLightMode();b.setMessage(Component.literal(AlienVpnConfig.isLightMode()?"Theme: Light":"Theme: Dark"));}));
        addRenderableWidget(new RoundedButton(sl+(sw+gap)*2,this.height/2+140,sw,22,Component.literal("Radius: "+AlienVpnConfig.cornerRadius()),b->{AlienVpnConfig.cycleCornerRadius();b.setMessage(Component.literal("Radius: "+AlienVpnConfig.cornerRadius()));}));
        refresh();
    }
    private void refresh(){
        loading=true;status="Checking both Germany directories...";
        ServerDirectory.fetchAll().whenComplete((result,error)->Minecraft.getInstance().execute(()->{
            loading=false;
            if(error!=null){servers=List.of();status="Could not reach the server directories.";}
            else{servers=result;status=servers.size()+" online server(s) found across both directories.";if(servers.isEmpty())status="No online WireGuard endpoints are registered yet.";}
        }));
    }
    private void chooseRandom(){
        if(servers.isEmpty()){status="No online servers available. Refresh after a server is registered.";selected="No server selected";return;}
        ServerDirectory.Server s=servers.get(ThreadLocalRandom.current().nextInt(servers.size()));
        selected=s.name()+(s.city().isBlank()?"":" - "+s.city());
        status="Random server selected. VPN tunnel setup is not configured yet.";
    }
    private void connect(){
        if(servers.isEmpty()){status="Cannot connect: no real online VPN endpoint is registered.";return;}
        status="Directory reachable; secure client provisioning and tunnel service are still required.";
    }
    @Override public void extractRenderState(GuiGraphicsExtractor g){
        int c=this.width/2,top=this.height/2-112,bottom=this.height/2+170,r=AlienVpnConfig.cornerRadius();
        rounded(g,c-176,top-2,c+176,bottom+2,r+2,0x5535C9FF);
        rounded(g,c-174,top,c+174,bottom,r,AlienVpnConfig.isLightMode()?0xDDEAF6FF:0xD9152347);
        rounded(g,c-56,top+12,c+56,top+15,2,AlienVpnConfig.accentColor());
        super.extractRenderState(g);
        g.centeredText(this.font,"ALIENVPN",c,this.height/2-92,AlienVpnConfig.isLightMode()?0xFF17243A:0xFFFFFFFF);
        g.centeredText(this.font,"GERMANY • RANDOM SERVER",c,this.height/2-68,AlienVpnConfig.accentColor());
        g.centeredText(this.font,selected,c,this.height/2-34,AlienVpnConfig.isLightMode()?0xFF17243A:0xFFFFFFFF);
        g.centeredText(this.font,status,c,this.height/2-12,AlienVpnConfig.isLightMode()?0xFF34445C:0xFFD8E8FF);
        if(loading)g.centeredText(this.font,"Please wait...",c,this.height/2+4,0xFF8ADFFF);
    }
    private static void rounded(GuiGraphicsExtractor g,int left,int top,int right,int bottom,int radius,int color){
        int r=Math.max(0,Math.min(radius,Math.min((right-left)/2,(bottom-top)/2)));
        for(int y=-r;y<=r;y++){int inset=r==0?0:r-(int)Math.floor(Math.sqrt((double)r*r-(double)y*y));g.fill(left+inset,top+r+y,right-inset,top+r+y+1,color);}
        if(bottom-top>r*2)g.fill(left,top+r,right,bottom-r,color);
    }
    @Override public boolean isPauseScreen(){return false;}
}
