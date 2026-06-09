package lk.ijse;

import jdk.net.Sockets;

public class ClientController {
    Document eke tiyenne me tika. mata meke widyata ona

    System Overview
    1.The Server runs as a console application, manages the aution state, and communicates with all connected clients.
        2.each cients runs a JavaFX GUI allowing a bidder to join with a username, view live bid updates, and place their own bids.
        3.the server validates each bid (must be higher than the current highest bid) and broadcasts the result to all clients.
    4.when the aution ends(via a server command), the server announces the winner to all clients.


    Feature Breakdown
            1.Server(Console Application)
        use server socket to listen on port 6000
    Accept multiple simultaneous client connections
    for each client, spawn a dedicated client handler thread
    maintain shared auction state:
    Item name(hardcoded, e.g- "vintage watch"),
        Starting price (e.g- LKR 5,000),
            Current highest bid and the bidder who placed

            On  receving a bid form a client:
    If the bid > current highest bid: accept it,update state, broadcast to all clients
            If the bid <= current highest bid: reject it, notify only clients

            Server operater can type END in the console to close the aution and broadcast the winner.

    display server logs for: client connections, bids recived (valid/invalid), disconnections, and aution end.


    2. client(java FX application)
        On lanch, prompt the user for a username and server IP(local host is acceptable).
    connect to the server using TCP Sockets on port 6000.
    Once connected display:
    Item name and starting Price
    Current highest bid (Updates live as bids come in)
        A Scrollable Text area showing the bid history
            A text field and 'place bid' button to submit a bid amount

            If a bid is rejected, display a clear error message in the Text area
    when the aution ends, display the winner announcement prominently and disable the bid input.
        provide a'Disconect' button to safely leave the getAution

            Recomended UI layout
    Top Bar - Username label + Disconnect button
            Info Panel - Item Name | Current Highest bid(auto-updating label)
        Center - Text Area (Scrollable) - live bid history feed
            Bottom - TextField for bid amount + 'Place bid' button

    public communicates getWith() {
        return with;
    }
}
